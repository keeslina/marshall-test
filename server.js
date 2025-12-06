const express = require('express');
const bodyParser = require('body-parser');
const axios = require('axios');
const xml2js = require('xml2js');
const http = require('http');

const app = express();
const PORT = 3000;

app.use(bodyParser.json());
app.use(express.static('public'));

// --- JOUW SPEAKERS ---
const SPEAKERS = [
    { id: 0, ip: '192.168.68.106', name: 'Marshall Links', session: null, queue: Promise.resolve() },
    { id: 1, ip: '192.168.68.107', name: 'Marshall Rechts', session: null, queue: Promise.resolve() }
];

const PIN = '1234';
const MAX_VOL = 32;

const parser = new xml2js.Parser({ explicitArray: false });

const axiosInstance = axios.create({
    httpAgent: new http.Agent({ keepAlive: false }),
    headers: { 'Connection': 'close' },
    timeout: 3000
});

// Wachtrij om crashes te voorkomen
function queueRequest(speakerId, task) {
    const speaker = SPEAKERS[speakerId];
    speaker.queue = speaker.queue.then(async () => {
        await new Promise(r => setTimeout(r, 200));
        return task();
    }).catch(err => console.error(`Queue error speaker ${speakerId}:`, err.message));
    return speaker.queue;
}

// --- CORE ---

async function getSession(speakerIndex) {
    const s = SPEAKERS[speakerIndex];
    const url = `http://${s.ip}/fsapi/CREATE_SESSION?pin=${PIN}`;
    try {
        const res = await axiosInstance.get(url);
        const xml = await parser.parseStringPromise(res.data);
        if (xml.fsapiResponse.sessionId) {
            s.session = xml.fsapiResponse.sessionId;
            return s.session;
        }
    } catch (e) { console.error(`Sessie fout ${s.ip}`); }
    return null;
}

async function sendRaw(index, path, action = 'GET', value = null) {
    let s = SPEAKERS[index];
    if (!s.session) await getSession(index);

    let url = `http://${s.ip}/fsapi/${action}/${path}?pin=${PIN}&sid=${s.session}`;
    if (value !== null) url += `&value=${value}`;

    try {
        const res = await axiosInstance.get(url);
        const xml = await parser.parseStringPromise(res.data);
        if (xml.fsapiResponse.status === 'FS_PACKET_BAD') {
            s.session = null;
            return await sendRaw(index, path, action, value);
        }
        return xml;
    } catch (e) {
        if (e.code === 'ECONNRESET') return { error: 'hang_up' };
        return { error: 'connect_error' };
    }
}

async function send(index, path, action = 'GET', value = null) {
    return queueRequest(index, () => sendRaw(index, path, action, value));
}

// --- API ---

app.get('/api/status', async (req, res) => {
    const promises = SPEAKERS.map(async (s, i) => {
        const info = {
            id: i, ip: s.ip, name: s.name,
            volume: 0, online: false,
            nowPlaying: "Standby / Laden...",
            artist: "",
            presets: []
        };

        // 1. Check Naam (Is hij online?)
        const rName = await send(i, 'netRemote.sys.info.friendlyName');
        if (rName && rName.fsapiResponse && rName.fsapiResponse.status === 'FS_OK') {
            info.online = true;
            info.name = rName.fsapiResponse.value.c8_array;

            // 2. Volume
            const rVol = await send(i, 'netRemote.sys.audio.volume');
            if(rVol && rVol.fsapiResponse && rVol.fsapiResponse.value) {
                const steps = parseInt(rVol.fsapiResponse.value.u8);
                info.volume = Math.round((steps / MAX_VOL) * 100);
            }

            // 3. WAT SPEELT ER NU? (De vervanging voor preset namen)
            // We halen 'name' (Zendernaam) en 'text' (Artiest/Track) op
            const rTrack = await send(i, 'netRemote.play.info.name');
            const rArtist = await send(i, 'netRemote.play.info.text');

            if (rTrack && rTrack.fsapiResponse && rTrack.fsapiResponse.value) {
                info.nowPlaying = rTrack.fsapiResponse.value.c8_array;
            }
            if (rArtist && rArtist.fsapiResponse && rArtist.fsapiResponse.value) {
                info.artist = rArtist.fsapiResponse.value.c8_array;
            }
        }

        // Genereer gewoon 7 knoppen, we kunnen de namen helaas niet lezen
        for(let k=0; k<7; k++) info.presets.push({key: k, name: `Preset ${k+1}`});

        return info;
    });

    const data = await Promise.all(promises);
    res.json(data);
});

app.post('/api/volume', async (req, res) => {
    const { id, val } = req.body;
    const steps = Math.round((val / 100) * MAX_VOL);
    send(id, 'netRemote.sys.audio.volume', 'SET', steps);
    res.json({ok: true});
});

app.post('/api/preset', async (req, res) => {
    const { id, key } = req.body;
    console.log(`Speaker ${id}: Keuze voor Preset ${key}`);

    queueRequest(id, async () => {
        // Unlock & Select
        await sendRaw(id, 'netRemote.nav.state', 'SET', 1);
        await new Promise(r => setTimeout(r, 150));
        let r = await sendRaw(id, 'netRemote.nav.action.selectPreset', 'SET', key);

        if (r.fsapiResponse && r.fsapiResponse.status === 'FS_NODE_BLOCKED') {
            await sendRaw(id, 'netRemote.sys.mode', 'SET', 4); // Forceer Internet Radio
            await new Promise(r => setTimeout(r, 1500));
            await sendRaw(id, 'netRemote.nav.state', 'SET', 1);
            await sendRaw(id, 'netRemote.nav.action.selectPreset', 'SET', key);
        }
    });

    res.json({ success: true });
});

app.listen(PORT, () => {
    console.log(`Marshall Server draait op http://localhost:${PORT}`);
});