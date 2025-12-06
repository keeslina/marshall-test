package com.frontier_silicon.NetRemoteLib.Node;

import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.loggerlib.LogLevel;
import java.util.HashMap;
import java.util.Map;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public abstract class NodeListItem {
    protected Map<Field, Object> Value = new HashMap(Field.values().length);

    public enum AlarmSource {
        Buzzer,
        DAB,
        FM,
        Ipod
    }

    public enum DeviceState {
        Disconnected,
        Connected,
        Paired
    }

    protected enum Field {
        key,
        id,
        selectable,
        label,
        min,
        max,
        langlabel,
        index,
        freq,
        ssid,
        privacy,
        wpscapability,
        name,
        type,
        subtype,
        on,
        time,
        duration,
        source,
        preset,
        repeat,
        date,
        volume,
        udn,
        friendlyname,
        ipaddress,
        audiosyncversion,
        groupid,
        groupname,
        grouprole,
        clientnumber,
        streamable,
        region,
        modetype,
        devicestate,
        devicename,
        uniqid,
        rssi,
        blob,
        artworkurl,
        description,
        optionscount,
        graphicuri,
        contextmenu,
        formitemtype,
        artist,
        systemid,
        systemrole,
        systemname,
        playlisturl
    }

    public enum FieldContextMenu {
        False,
        True
    }

    public enum FieldGroupRole {
        No_Group,
        Client,
        Server
    }

    public enum FieldRepeat {
        Empty,
        Everyday,
        Once,
        Weekend,
        Weekday
    }

    public enum FieldSource {
        Manual,
        DAB,
        FM,
        SNTP
    }

    public enum FieldSubType {
        None,
        Station,
        Podcast,
        Track,
        Text,
        Password,
        Options,
        Submit,
        Button,
        Disabled
    }

    public enum FieldType {
        Directory,
        PlayableItem,
        SearchDirectory,
        Unknown,
        FormItem,
        MessageItem,
        AmazonLogin,
        FetchErrItem
    }

    public enum FormItemType {
        STRING,
        PASSWORD,
        COMBOBOX,
        BUTTON,
        DESCRIPTION
    }

    public enum ModeType {
        Generic,
        ModeSpecific
    }

    public enum SystemRole {
        Independent,
        Primary,
        Secondary
    }

    protected NodeListItem(Node item) throws NodeDefs.NodeParseErrorException {
        Node key;
        String keyValue;
        NamedNodeMap attr = item.getAttributes();
        if (attr == null || (key = attr.getNamedItem("key")) == null || (keyValue = key.getNodeValue()) == null) {
            throw new NodeDefs.NodeParseErrorException();
        }
        this.Value.put(Field.key, Long.valueOf(keyValue));
        NodeList fields = item.getChildNodes();
        for (int loop = 0; loop < fields.getLength(); loop++) {
            Node field = fields.item(loop);
            if (field.getNodeName().equals("field")) {
                NamedNodeMap attr2 = field.getAttributes();
                if (attr2 != null) {
                    Node fieldNameAttr = attr2.getNamedItem("name");
                    if (fieldNameAttr != null) {
                        String fieldName = fieldNameAttr.getNodeValue();
                        if (fieldName != null) {
                            String fieldName2 = fieldName.toLowerCase();
                            Field fieldAsEnum = null;
                            try {
                                fieldAsEnum = Field.valueOf(fieldName2);
                            } catch (Exception e) {
                            }
                            if (fieldAsEnum != null) {
                                Node child = NodeDefs.GetFirstChildOfInterest(field);
                                if (child != null) {
                                    Object valueAsObject = NodeDefs.ParseValue(child);
                                    if (!Node.class.isAssignableFrom(valueAsObject.getClass())) {
                                        this.Value.put(fieldAsEnum, valueAsObject);
                                    } else {
                                        throw new NodeDefs.NodeParseErrorException();
                                    }
                                } else {
                                    throw new NodeDefs.NodeParseErrorException();
                                }
                            } else {
                                NetRemote.log(LogLevel.Error, fieldName2 + " field is not implemented yet in NetRemote nodes");
                            }
                        } else {
                            throw new NodeDefs.NodeParseErrorException();
                        }
                    } else {
                        throw new NodeDefs.NodeParseErrorException();
                    }
                } else {
                    throw new NodeDefs.NodeParseErrorException();
                }
            }
        }
    }

    /* access modifiers changed from: protected */
    public String getFieldByNameAsString(Field field) {
        if (this.Value.containsKey(field)) {
            return (String) this.Value.get(field);
        }
        return null;
    }

    /* access modifiers changed from: protected */
    public Long getFieldByNameAsLong(Field field) {
        if (this.Value.containsKey(field)) {
            return (Long) this.Value.get(field);
        }
        return null;
    }

    /* access modifiers changed from: protected */
    public Object getFieldByName(Field field) {
        boolean z = false;
        if (this.Value.containsKey(field)) {
            Object value = this.Value.get(field);
            switch (field) {
                case streamable:
                case selectable:
                case privacy:
                case wpscapability:
                    if (value == null) {
                        return false;
                    }
                    if (((Long) value).longValue() != 0) {
                        z = true;
                    }
                    return Boolean.valueOf(z);
                case type:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return FieldType.Directory;
                        case 1:
                            return FieldType.PlayableItem;
                        case 2:
                            return FieldType.SearchDirectory;
                        case 3:
                            return FieldType.Unknown;
                        case 4:
                            return FieldType.FormItem;
                        case 5:
                            return FieldType.MessageItem;
                        case 6:
                            return FieldType.AmazonLogin;
                        case 255:
                            return FieldType.FetchErrItem;
                    }
                case subtype:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return FieldSubType.None;
                        case 1:
                            return FieldSubType.Station;
                        case 2:
                            return FieldSubType.Podcast;
                        case 3:
                            return FieldSubType.Track;
                        case 4:
                            return FieldSubType.Text;
                        case 5:
                            return FieldSubType.Password;
                        case 6:
                            return FieldSubType.Options;
                        case 7:
                            return FieldSubType.Submit;
                        case 8:
                            return FieldSubType.Button;
                        case 9:
                            return FieldSubType.Disabled;
                    }
                case repeat:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return FieldRepeat.Empty;
                        case 1:
                            return FieldRepeat.Everyday;
                        case 2:
                            return FieldRepeat.Once;
                        case 3:
                            return FieldRepeat.Weekend;
                        case 4:
                            return FieldRepeat.Weekday;
                    }
                case grouprole:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return FieldGroupRole.No_Group;
                        case 1:
                            return FieldGroupRole.Client;
                        case 2:
                            return FieldGroupRole.Server;
                    }
                case source:
                    String strSource = (String) value;
                    if (strSource.contentEquals("DAB")) {
                        return FieldSource.DAB;
                    }
                    if (strSource.contentEquals("FM")) {
                        return FieldSource.FM;
                    }
                    if (strSource.contentEquals("NETWORK")) {
                        return FieldSource.SNTP;
                    }
                    if (strSource.contentEquals("SNTP")) {
                        return FieldSource.SNTP;
                    }
                    if (strSource.contentEquals("NO_UPDATE")) {
                        return FieldSource.Manual;
                    }
                    break;
                case modetype:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return ModeType.Generic;
                        case 1:
                            return ModeType.ModeSpecific;
                    }
                case devicestate:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return DeviceState.Disconnected;
                        case 1:
                            return DeviceState.Connected;
                        case 2:
                            return DeviceState.Paired;
                    }
                case formitemtype:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return FormItemType.STRING;
                        case 1:
                            return FormItemType.PASSWORD;
                        case 2:
                            return FormItemType.COMBOBOX;
                        case 3:
                            return FormItemType.BUTTON;
                        case 4:
                            return FormItemType.DESCRIPTION;
                    }
                case contextmenu:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return FieldContextMenu.False;
                        case 1:
                            return FieldContextMenu.True;
                    }
                case systemrole:
                    switch (((Long) value).intValue()) {
                        case 0:
                            return SystemRole.Independent;
                        case 1:
                            return SystemRole.Primary;
                        case 2:
                            return SystemRole.Secondary;
                    }
                default:
                    return value;
            }
        }
        return null;
    }

    public Long getKey() {
        return (Long) getFieldByName(Field.key);
    }

    /* access modifiers changed from: protected */
    public boolean getSelectable() {
        return ((Boolean) getFieldByName(Field.selectable)).booleanValue();
    }

    /* access modifiers changed from: protected */
    public void setSelectable() {
        this.Value.put(Field.selectable, 1L);
    }

    /* access modifiers changed from: protected */
    public String getSSID() {
        return (String) getFieldByName(Field.ssid);
    }

    /* access modifiers changed from: protected */
    public boolean getPrivacy() {
        return ((Boolean) getFieldByName(Field.privacy)).booleanValue();
    }

    /* access modifiers changed from: protected */
    public boolean getWpsCapability() {
        return ((Boolean) getFieldByName(Field.wpscapability)).booleanValue();
    }

    /* access modifiers changed from: protected */
    public FieldType getEType() {
        return (FieldType) getFieldByName(Field.type);
    }

    /* access modifiers changed from: protected */
    public FieldSubType getSubType() {
        return (FieldSubType) getFieldByName(Field.subtype);
    }

    /* access modifiers changed from: protected */
    public boolean getOn() {
        return ((Boolean) getFieldByName(Field.on)).booleanValue();
    }

    /* access modifiers changed from: protected */
    public FieldContextMenu getContextMenu() {
        return (FieldContextMenu) getFieldByName(Field.contextmenu);
    }

    /* access modifiers changed from: protected */
    public FormItemType getFormItemType() {
        return (FormItemType) getFieldByName(Field.formitemtype);
    }

    /* access modifiers changed from: protected */
    public FieldSource getSource() {
        return (FieldSource) getFieldByName(Field.source);
    }

    /* access modifiers changed from: protected */
    public FieldRepeat getRepeat() {
        return (FieldRepeat) getFieldByName(Field.repeat);
    }

    /* access modifiers changed from: protected */
    public FieldGroupRole getGroupRole() {
        return (FieldGroupRole) getFieldByName(Field.grouprole);
    }

    /* access modifiers changed from: protected */
    public SystemRole getSystemRole() {
        return (SystemRole) getFieldByName(Field.systemrole);
    }

    /* access modifiers changed from: protected */
    public boolean getStreamable() {
        Boolean isStreamable = (Boolean) getFieldByName(Field.streamable);
        if (isStreamable == null) {
            isStreamable = false;
        }
        return isStreamable.booleanValue();
    }

    /* access modifiers changed from: protected */
    public ModeType getModeType() {
        return (ModeType) getFieldByName(Field.modetype);
    }

    /* access modifiers changed from: protected */
    public DeviceState getDeviceState() {
        return (DeviceState) getFieldByName(Field.devicestate);
    }

    /* access modifiers changed from: protected */
    public AlarmSource getAlarmSource() {
        if (this.Value.containsKey(Field.source)) {
            switch (((Long) this.Value.get(Field.source)).intValue()) {
                case 0:
                    return AlarmSource.Buzzer;
                case 1:
                    return AlarmSource.DAB;
                case 2:
                    return AlarmSource.FM;
                case 3:
                    return AlarmSource.Ipod;
            }
        }
        return null;
    }

    public String toString() {
        String label = getFieldByNameAsString(Field.label);
        return label != null ? label : super.toString();
    }
}
