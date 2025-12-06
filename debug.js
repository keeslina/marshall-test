const axios = require('axios');
const xml2js = require('xml2js');

// Prik hier 1 IP in van een werkende speaker
const IP = '192.168.68.106';
const PIN = '1234';

const parser = new xml2js.Parser({ explicitArray: false });

async function runDebug() {
    console.log(`--- DEBUGGING ${IP} ---`);

    // 1. Sessie maken
    console.log("1. Sessie aanmaken...");
    let sid = null;
    try {
        const r1 = await axios.get(`http://${IP}/fsapi/CREATE_SESSION?pin=${PIN}`);
        const json1 = await parser.parseStringPromise(r1.data);
        sid = json1.fsapiResponse.sessionId;
        console.log(`✅ Sessie ID: ${sid}`);
    } catch (e) {
        console.error("❌ Kon geen sessie maken. Check IP.");
        return;
    }

    // 2. Ruwe Volume Data checken
    console.log("\n2. Volume ophalen (RAW XML)...");
    try {
        const r2 = await axios.get(`http://${IP}/fsapi/GET/netRemote.sys.audio.volume?pin=${PIN}&sid=${sid}`);
        console.log("--- RAW XML START ---");
        console.log(r2.data);
        console.log("--- RAW XML END ---");
    } catch (e) {
        console.error("❌ Fout bij volume:", e.message);
    }

    // 3. Ruwe Presets checken (Met Pagination parameters)
    console.log("\n3. Navigatie Unlocken & Presets halen...");
    try {
        // Unlock
        await axios.get(`http://${IP}/fsapi/SET/netRemote.nav.state?pin=${PIN}&sid=${sid}&value=1`);

        // Haal lijst op met expliciete parameters (Vaak is dit het probleem!)
        // We vragen item 0 t/m 10
        const url = `http://${IP}/fsapi/LIST/netRemote.nav.presets?pin=${PIN}&sid=${sid}&startItem=0&maxItems=10`;
        const r3 = await axios.get(url);

        console.log("--- RAW PRESET XML START ---");
        console.log(r3.data);
        console.log("--- RAW PRESET XML END ---");

    } catch (e) {
        console.error("❌ Fout bij presets:", e.message);
    }
}

runDebug();