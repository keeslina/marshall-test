package com.frontier_silicon.NetRemoteLib.Node;

import com.apps_lib.multiroom.presets.PresetTypeNames;
import com.frontier_silicon.NetRemoteLib.Node.BaseSysCapsValidModes;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import org.w3c.dom.Node;

public class NodeSysCapsValidModes extends BaseSysCapsValidModes {
    public NodeSysCapsValidModes(Node value) throws NodeDefs.NodeParseErrorException {
        super(value);
    }

    public enum Mode {
        IR,
        Spotify,
        MP,
        LastFM,
        Pandora,
        DAB,
        FM,
        iPod,
        AuxIn,
        AuxIn2,
        DMR,
        Bluetooth,
        CustomMode1,
        CustomMode2,
        CustomMode3,
        CustomMode4,
        CustomMode5,
        AirPlay,
        Cast,
        Standby,
        Audsync,
        AIRABLE_DEEZER,
        AIRABLE_NAPSTER,
        AIRABLE_QOBUZ,
        AIRABLE_TIDAL,
        AIRABLE_ALDI,
        AIRABLE_HOFER,
        AIRABLE_AMAZON_MP,
        CD,
        OPTICAL,
        RCA,
        None,
        UnknownMode;

        @Deprecated
        public String toString() {
            switch (this) {
                case IR:
                    return "Internet Radio";
                case Spotify:
                    return PresetTypeNames.Spotify;
                case MP:
                    return "Music Player";
                case LastFM:
                    return "Last.fm";
                case Pandora:
                    return "Pandora";
                case DAB:
                    return "DAB";
                case FM:
                    return "FM";
                case iPod:
                    return "iPod";
                case AuxIn:
                    return "AUX In";
                case AuxIn2:
                    return "AUX 2 In";
                case DMR:
                    return "DMR";
                case Bluetooth:
                    return "Bluetooth";
                case CustomMode1:
                    return "Custom Mode1";
                case CustomMode2:
                    return "Custom Mode2";
                case CustomMode3:
                    return "Custom Mode3";
                case CustomMode4:
                    return "Custom Mode4";
                case CustomMode5:
                    return "Custom Mode5";
                case AirPlay:
                    return "AirPlay";
                case Cast:
                    return "Cast";
                case Standby:
                    return "Standby";
                case Audsync:
                    return "Audsync";
                case None:
                    return "None";
                case AIRABLE_DEEZER:
                    return "Deezer";
                case AIRABLE_NAPSTER:
                    return "Napster";
                case AIRABLE_QOBUZ:
                    return "Qobuz";
                case AIRABLE_TIDAL:
                    return "TIDAL";
                case AIRABLE_ALDI:
                    return "Aldi";
                case AIRABLE_HOFER:
                    return "Hofer";
                case AIRABLE_AMAZON_MP:
                    return "Amazon";
                case CD:
                    return "CD";
                case OPTICAL:
                    return "Optical in";
                case UnknownMode:
                    return "Unknown Mode";
                case RCA:
                    return "RCA";
                default:
                    return super.toString();
            }
        }
    }

    public static Mode ConvertIdToEnum(String id) {
        if (id.equals(PresetTypeNames.IR)) {
            return Mode.IR;
        }
        if (id.equals(PresetTypeNames.Spotify)) {
            return Mode.Spotify;
        }
        if (id.equals("MP") || id.equals("NETWORK")) {
            return Mode.MP;
        }
        if (id.equals("LASTFM")) {
            return Mode.LastFM;
        }
        if (id.equals("PANDORA")) {
            return Mode.Pandora;
        }
        if (id.equals("DAB")) {
            return Mode.DAB;
        }
        if (id.equals("FM")) {
            return Mode.FM;
        }
        if (id.equals("IPOD")) {
            return Mode.iPod;
        }
        if (id.equals("AUXIN")) {
            return Mode.AuxIn;
        }
        if (id.equals("AUXIN2")) {
            return Mode.AuxIn2;
        }
        if (id.equals("DMR")) {
            return Mode.DMR;
        }
        if (id.equals("Bluetooth")) {
            return Mode.Bluetooth;
        }
        if (id.equals("CustomMode1")) {
            return Mode.CustomMode1;
        }
        if (id.equals("CustomMode2")) {
            return Mode.CustomMode2;
        }
        if (id.equals("CustomMode3")) {
            return Mode.CustomMode3;
        }
        if (id.equals("CustomMode4")) {
            return Mode.CustomMode4;
        }
        if (id.equals("CustomMode5")) {
            return Mode.CustomMode5;
        }
        if (id.equals("Airplay")) {
            return Mode.AirPlay;
        }
        if (id.equals("Google Cast")) {
            return Mode.Cast;
        }
        if (id.equals("Standby")) {
            return Mode.Standby;
        }
        if (id.equals("Audsync")) {
            return Mode.Audsync;
        }
        if (id.equals("None")) {
            return Mode.None;
        }
        if (id.equals("AIRABLE_DEEZER")) {
            return Mode.AIRABLE_DEEZER;
        }
        if (id.equals("AIRABLE_NAPSTER")) {
            return Mode.AIRABLE_NAPSTER;
        }
        if (id.equals("AIRABLE_QOBUZ")) {
            return Mode.AIRABLE_QOBUZ;
        }
        if (id.equals("AIRABLE_TIDAL")) {
            return Mode.AIRABLE_TIDAL;
        }
        if (id.equals("AIRABLE_ALDI")) {
            return Mode.AIRABLE_ALDI;
        }
        if (id.equals("AIRABLE_HOFER")) {
            return Mode.AIRABLE_HOFER;
        }
        if (id.equals("AIRABLE_AMAZON_MP")) {
            return Mode.AIRABLE_AMAZON_MP;
        }
        if (id.equals("CD")) {
            return Mode.CD;
        }
        if (id.equals("OPTICAL")) {
            return Mode.OPTICAL;
        }
        if (id.equals("RCA")) {
            return Mode.RCA;
        }
        return Mode.UnknownMode;
    }

    public NodeSysMode GetNodeForSettingMode(Mode requiredMode) {
        for (NodeListItem item : this.Items) {
            BaseSysCapsValidModes.ListItem modeItem = (BaseSysCapsValidModes.ListItem) item;
            Mode mode = ConvertIdToEnum(modeItem.getId());
            if (mode != null && mode == requiredMode) {
                return new NodeSysMode(modeItem.getKey());
            }
        }
        return null;
    }

    public Mode GetModeAsEnum(NodeSysMode modeNode) {
        for (NodeListItem item : this.Items) {
            BaseSysCapsValidModes.ListItem modeItem = (BaseSysCapsValidModes.ListItem) item;
            if (modeItem.getKey().equals(modeNode.getValue())) {
                return ConvertIdToEnum(modeItem.getId());
            }
        }
        return Mode.None;
    }

    public NodeListItem GetModeAsListItem(NodeSysMode modeNode) {
        for (NodeListItem item : this.Items) {
            BaseSysCapsValidModes.ListItem modeItem = (BaseSysCapsValidModes.ListItem) item;
            if (modeItem.getKey().equals(modeNode.getValue())) {
                return modeItem;
            }
        }
        return null;
    }

    public Boolean containsMode(Mode mode) {
        for (NodeListItem item : this.Items) {
            if (ConvertIdToEnum(((BaseSysCapsValidModes.ListItem) item).getId()) == mode) {
                return true;
            }
        }
        return false;
    }
}
