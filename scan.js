const axios = require('axios');
const xml2js = require('xml2js');

// We testen op 1 speaker
const IP = '192.168.68.107';
const PIN = '1234';

const parser = new xml2js.Parser({ explicitArray: false });

// Lijst met mogelijke verstopplekken voor Preset 1
const PATHS_TO_TEST = [
    'netRemote.nav.presets.0.name',             // Standaard
    'netRemote.nav.presets.0.c8_array',         // Variatie
    'netRemote.sys.audio.presets.0.name',       // Oudere Frontier Silicon
    'netRemote.sys.audio.presets.0.c8_array',
    'netRemote.nav.p.0.name',                   // Afkorting
    'netRemote.play.info.name',                 // Huidige track naam
    'netRemote.play.info.text',                 // Huidige artiest/tekst
    'netRemote.sys.info.version',               // Firmware versie (om te checken of connectie werkt)
];

async function scan() {
    console.log(`--- START SCAN OP ${IP} ---`);

    // 1. Sessie maken
    let sid = null;
    try {
        const r = await axios.get(`http://${IP}/fsapi/CREATE_SESSION?pin=${PIN}`);
        const json = await parser.parseStringPromise(r.data);
        sid = json.fsapiResponse.sessionId;
        console.log(`✅ Sessie: ${sid}`);
    } catch (e) {
        console.error("❌ Kon geen sessie maken. Stop.");
        return;
    }

    // 2. Unlocken (voor de zekerheid)
    try {
        await axios.get(`http://${IP}/fsapi/SET/netRemote.nav.state?pin=${PIN}&sid=${sid}&value=1`);
    } catch(e) {}

    // 3. De lijst afvuren
    for (const path of PATHS_TO_TEST) {
        process.stdout.write(`Testen van: ${path} ... `);
        try {
            const url = `http://${IP}/fsapi/GET/${path}?pin=${PIN}&sid=${sid}`;
            const res = await axios.get(url, { timeout: 1000 });
            const xml = await parser.parseStringPromise(res.data);

            if (xml.fsapiResponse.status === 'FS_OK') {
                // Waarde vinden
                let val = "Leeg";
                if (xml.fsapiResponse.value) {
                    if (xml.fsapiResponse.value.c8_array) val = xml.fsapiResponse.value.c8_array;
                    else if (xml.fsapiResponse.value.u8) val = xml.fsapiResponse.value.u8;
                    else val = JSON.stringify(xml.fsapiResponse.value);
                }
                console.log(`✅ GEVONDEN! -> "${val}"`);
            } else {
                console.log(`❌ (${xml.fsapiResponse.status})`);
            }
        } catch (e) {
            if (e.response && e.response.status === 404) console.log("❌ 404 (Bestaat niet)");
            else console.log(`❌ Error: ${e.message}`);
        }
    }
    console.log("--- SCAN KLAAR ---");
}

scan();