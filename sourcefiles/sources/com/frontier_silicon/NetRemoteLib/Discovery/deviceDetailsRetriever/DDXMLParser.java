package com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Discovery.DeviceRecord;
import com.frontier_silicon.NetRemoteLib.Discovery.deviceDetailsRetriever.IDeviceDetailsListener;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Radio.RadioHttpUtil;
import com.frontier_silicon.NetRemoteLib.utils.VendorIDsUtil;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import io.fabric.sdk.android.services.settings.SettingsJsonConstants;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import javax.jmdns.impl.constants.DNSConstants;
import okhttp3.Request;
import okhttp3.Response;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class DDXMLParser implements Runnable {
    private static final String MINUS_DIVIDER = "-";
    private static final String MULTIROOM_CAPABLE_FEATURE_ALT_STR = "audsync";
    private static final String MULTIROOM_CAPABLE_FEATURE_STR = "audiosync";
    private static final String UDN_PREFIX_TO_REMOVE = "UUID:";
    private IDeviceDetailsListener mDeviceDetailsListener;
    private DeviceRecord mDeviceRecord;
    private String[] mFirmwareBlacklist;
    private IDeviceDetailsListener.EDeviceDetailsResult mResult = IDeviceDetailsListener.EDeviceDetailsResult.OTHER_ERROR;
    private String[] mVendorIds;

    public DDXMLParser(DeviceRecord deviceRecord, String[] vendorIds, String[] firmwareBlacklist, IDeviceDetailsListener deviceDetailsListener) {
        this.mDeviceRecord = deviceRecord;
        this.mVendorIds = vendorIds;
        this.mFirmwareBlacklist = firmwareBlacklist;
        this.mDeviceDetailsListener = deviceDetailsListener;
    }

    public void run() {
        Document document = getResponse(this.mDeviceRecord.deviceInfoLocation);
        if (this.mResult == IDeviceDetailsListener.EDeviceDetailsResult.TIMEOUT_ERROR || this.mResult == IDeviceDetailsListener.EDeviceDetailsResult.CONNECTION_REFUSED) {
            document = getResponse(this.mDeviceRecord.deviceInfoLocation);
        }
        IDeviceDetailsListener.EDeviceDetailsResult result = parse(document, this.mDeviceRecord);
        if (result == IDeviceDetailsListener.EDeviceDetailsResult.SUCCESS) {
            notifyListenerOnDeviceDetailsRetrieved(this.mDeviceRecord);
        } else {
            notifyListenerOnDeviceDetailsError(this.mDeviceRecord, result);
        }
        dispose();
    }

    private void dispose() {
        this.mDeviceRecord = null;
        this.mVendorIds = null;
        this.mFirmwareBlacklist = null;
        this.mDeviceDetailsListener = null;
    }

    private Document getResponse(String urlAddress) {
        NetRemote.log(LogLevel.Info, "DDXMLParser Requesting: " + urlAddress);
        try {
            Response response = NetRemote.getOkHttpClient().newCall(new Request.Builder().url(urlAddress).build()).execute();
            if (response.isSuccessful()) {
                NetRemote.log(LogLevel.Info, "DDXMLParser Response from " + urlAddress);
                Document document = RadioHttpUtil.getDocument(response.body().byteStream());
                response.close();
                this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.SUCCESS;
                return document;
            }
            NetRemote.log(LogLevel.Error, "DDXMLParser Request error at: " + urlAddress + ", code :" + response.code());
            this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.DDXML_NOT_FOUND_ERROR;
            return null;
        } catch (SocketTimeoutException e) {
            ThrowableExtension.printStackTrace(e);
            NetRemote.log(LogLevel.Error, "DDXMLParser Request error: " + e + " " + urlAddress);
            this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.TIMEOUT_ERROR;
            return null;
        } catch (ConnectException e2) {
            ThrowableExtension.printStackTrace(e2);
            NetRemote.log(LogLevel.Error, "DDXMLParser Request error: " + e2 + " " + urlAddress);
            String detailedMessage = e2.getCause().getMessage();
            if (detailedMessage == null || !detailedMessage.contains("ECONNREFUSED")) {
                this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.OTHER_ERROR;
                return null;
            }
            this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.CONNECTION_REFUSED;
            try {
                Thread.sleep(DNSConstants.CLOSE_TIMEOUT);
                return null;
            } catch (InterruptedException e1) {
                ThrowableExtension.printStackTrace(e1);
                return null;
            }
        } catch (IOException e3) {
            ThrowableExtension.printStackTrace(e3);
            NetRemote.log(LogLevel.Error, "DDXMLParser Request error: " + e3 + " " + urlAddress);
            this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.OTHER_ERROR;
            return null;
        }
    }

    public IDeviceDetailsListener.EDeviceDetailsResult parse(Document document, DeviceRecord record) {
        if (this.mResult == IDeviceDetailsListener.EDeviceDetailsResult.SUCCESS) {
            this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.XML_PARSE_ERROR;
            String friendlyName = null;
            String serialNumber = null;
            String udn = null;
            String multiroomVersion = null;
            boolean isMultiroomCapable = false;
            String modelName = null;
            String modelNumber = null;
            String modelDescription = null;
            String imageURL = null;
            boolean vendorIdIsValid = true;
            boolean isInBlacklist = false;
            boolean isMinuet = false;
            boolean isVenice = false;
            boolean isSG = false;
            boolean isStereoCapable = false;
            boolean hasGoogleCast = false;
            boolean hasAVS = false;
            if (document != null) {
                NodeList nodes = document.getElementsByTagName("pns:X_firmwareVersion");
                if (nodes.getLength() > 0) {
                    isInBlacklist = isFirmwareInBlacklist(nodes.item(0).getTextContent(), this.mFirmwareBlacklist);
                }
                NodeList nodes2 = document.getElementsByTagName("netRemoteVendorId");
                if (nodes2.getLength() > 0) {
                    vendorIdIsValid = VendorIDsUtil.isInVendorIDsList(nodes2.item(0).getTextContent(), this.mVendorIds);
                    if (!vendorIdIsValid) {
                        this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.WRONG_VENDOR_ID;
                    }
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find vendorId in XML for " + this.mDeviceRecord.ID);
                }
                NodeList nodes3 = document.getElementsByTagName("modelDescription");
                if (nodes3.getLength() > 0) {
                    modelDescription = nodes3.item(0).getTextContent();
                    if (modelDescription.contains("ns")) {
                        isMinuet = true;
                    } else if (modelDescription.contains("ir")) {
                        isVenice = true;
                    } else {
                        isVenice = true;
                    }
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find modelDescription in XML for " + this.mDeviceRecord.ID);
                    isVenice = true;
                }
                NodeList nodes4 = document.getElementsByTagName("friendlyName");
                if (nodes4.getLength() > 0) {
                    friendlyName = nodes4.item(0).getTextContent();
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find Friendly Name in XML for " + this.mDeviceRecord.ID);
                }
                NodeList nodes5 = document.getElementsByTagName("serialNumber");
                if (nodes5.getLength() > 0) {
                    serialNumber = nodes5.item(0).getTextContent();
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find Serial Number in XML for " + this.mDeviceRecord.ID);
                }
                NodeList nodes6 = document.getElementsByTagName("UDN");
                if (nodes6.getLength() > 0) {
                    udn = sanitizeUDN(nodes6.item(0).getTextContent());
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find UDN in XML for " + this.mDeviceRecord.ID);
                }
                NodeList nodes7 = document.getElementsByTagName("fsns:X_audSyncProtocolID");
                if (nodes7.getLength() > 0) {
                    multiroomVersion = sanitizeMultiroomVersion(nodes7.item(0).getTextContent());
                    try {
                        if (Integer.parseInt(multiroomVersion) < 128) {
                            isVenice = true;
                            isMinuet = false;
                        } else {
                            isVenice = false;
                            isMinuet = true;
                        }
                    } catch (NumberFormatException e) {
                        NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't parse fsns:AudioSyncProtocolID in XML for " + this.mDeviceRecord.ID);
                    }
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find fsns:AudioSyncProtocolID in XML for " + this.mDeviceRecord.ID);
                }
                NodeList nodes8 = document.getElementsByTagName("fsns:X_Features");
                if (nodes8.getLength() > 0) {
                    String features = nodes8.item(0).getTextContent();
                    if (!TextUtils.isEmpty(features)) {
                        String lowerCaseFeatures = features.toLowerCase();
                        isMultiroomCapable = hasMultiroomCapability(lowerCaseFeatures);
                        isSG = lowerCaseFeatures.contains("sg");
                        isStereoCapable = lowerCaseFeatures.contains("wsa");
                        hasGoogleCast = lowerCaseFeatures.contains("google cast");
                        hasAVS = lowerCaseFeatures.contains("avs");
                    }
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find fsns:X_Features in XML for " + this.mDeviceRecord.ID);
                }
                NodeList nodes9 = document.getElementsByTagName("modelName");
                if (nodes9.getLength() > 0) {
                    modelName = nodes9.item(0).getTextContent();
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find modelName in XML for " + this.mDeviceRecord.ID);
                }
                NodeList nodes10 = document.getElementsByTagName("modelNumber");
                if (nodes10.getLength() > 0) {
                    modelNumber = nodes10.item(0).getTextContent();
                } else {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find modelNumber in XML for " + this.mDeviceRecord.ID);
                }
                imageURL = retrieveLargestIconURL("image/png", SettingsJsonConstants.APP_ICON_KEY, document);
                if (imageURL == null) {
                    NetRemote.log(64, LogLevel.Warning, "DDXMLParser Couldn't find iconList in XML for " + this.mDeviceRecord.ID);
                }
            }
            if (!(!vendorIdIsValid || isInBlacklist || friendlyName == null || serialNumber == null || udn == null)) {
                if (!TextUtils.isEmpty(record.serialNumber) && !record.serialNumber.contentEquals(serialNumber)) {
                    return this.mResult;
                }
                record.friendlyName = friendlyName;
                record.serialNumber = serialNumber;
                record.UDN = udn;
                record.isMultiroomCapable = isMultiroomCapable;
                record.multiroomVersion = multiroomVersion;
                record.modelName = modelName;
                record.modelNumber = modelNumber;
                record.firmwareVersion = modelDescription;
                record.imageURL = imageURL;
                record.isMinuet = isMinuet;
                record.isVenice = isVenice;
                record.isSG = isSG;
                record.isStereoCapable = isStereoCapable;
                record.hasGoogleCast = hasGoogleCast;
                record.hasAVS = hasAVS;
                record.refreshTimeStamp();
                if (TextUtils.isEmpty(record.ID)) {
                    record.ID = getIDFromUDN(udn);
                }
                NetRemote.assertTrue(Boolean.valueOf(record.isComplete()));
                this.mResult = IDeviceDetailsListener.EDeviceDetailsResult.SUCCESS;
            }
        }
        return this.mResult;
    }

    public String retrieveLargestIconURL(String mimetype, String iconName, Document doc) {
        String retUrl = null;
        if (doc != null) {
            NodeList iconNodes = doc.getElementsByTagName(iconName);
            for (int idx = 0; idx < iconNodes.getLength(); idx++) {
                NodeList iconChildNodes = iconNodes.item(idx).getChildNodes();
                boolean hasMimetype = false;
                int currWidth = 0;
                String currUrl = null;
                for (int childIdx = 0; childIdx < iconChildNodes.getLength(); childIdx++) {
                    Node currChildNode = iconChildNodes.item(childIdx);
                    if (currChildNode.getNodeName().equalsIgnoreCase("mimetype")) {
                        if (mimetype.equalsIgnoreCase(currChildNode.getTextContent())) {
                            hasMimetype = true;
                        }
                    }
                    if (currChildNode.getNodeName().equalsIgnoreCase(SettingsJsonConstants.ICON_WIDTH_KEY)) {
                        currWidth = Integer.parseInt(currChildNode.getTextContent());
                    } else if (currChildNode.getNodeName().equalsIgnoreCase("url")) {
                        currUrl = currChildNode.getTextContent();
                    }
                }
                if (hasMimetype && currWidth > 0) {
                    retUrl = currUrl;
                }
            }
        }
        return retUrl;
    }

    public String sanitizeUDN(String udn) {
        if (!TextUtils.isEmpty(udn)) {
            return udn.toUpperCase().replace(UDN_PREFIX_TO_REMOVE, "");
        }
        return udn;
    }

    public String sanitizeMultiroomVersion(String multiroomVersion) {
        if (!TextUtils.isEmpty(multiroomVersion)) {
            return multiroomVersion.trim();
        }
        return multiroomVersion;
    }

    public boolean hasMultiroomCapability(String features) {
        if (TextUtils.isEmpty(features)) {
            return false;
        }
        String lowerCaseFeatures = features.toLowerCase();
        return lowerCaseFeatures.contains(MULTIROOM_CAPABLE_FEATURE_STR) || lowerCaseFeatures.contains(MULTIROOM_CAPABLE_FEATURE_ALT_STR);
    }

    public static boolean isFirmwareInBlacklist(String firmware, String[] firmwareBlacklist) {
        if (firmware == null) {
            return false;
        }
        for (String blockedFirmwarePart : firmwareBlacklist) {
            if (firmware.contains(blockedFirmwarePart)) {
                return true;
            }
        }
        return false;
    }

    private String getIDFromUDN(String udn) {
        if (TextUtils.isEmpty(udn)) {
            return "";
        }
        String[] udnSegments = udn.split(MINUS_DIVIDER);
        if (udnSegments.length > 0) {
            return udnSegments[udnSegments.length - 1].toUpperCase();
        }
        return "";
    }

    private void notifyListenerOnDeviceDetailsRetrieved(DeviceRecord deviceRecord) {
        if (this.mDeviceDetailsListener != null) {
            this.mDeviceDetailsListener.onDeviceDetailsRetrieved(deviceRecord);
        }
    }

    private void notifyListenerOnDeviceDetailsError(DeviceRecord deviceRecord, IDeviceDetailsListener.EDeviceDetailsResult error) {
        if (this.mDeviceDetailsListener != null) {
            this.mDeviceDetailsListener.onDeviceDetailsError(deviceRecord, error);
        }
    }
}
