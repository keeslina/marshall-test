package com.frontier_silicon.components.common;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.IGetNodesCallback;
import com.frontier_silicon.NetRemoteLib.Radio.ISetNodeCallback;
import com.frontier_silicon.NetRemoteLib.Radio.NodeErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.NodeResponse;
import com.frontier_silicon.NetRemoteLib.Radio.Radio;
import com.frontier_silicon.components.common.nodeCommunication.IListNodeListener;
import com.frontier_silicon.components.common.nodeCommunication.ListNodeCallback;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPublicKeySpec;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.xbill.DNS.utils.base16;

public class RadioNodeUtil {

    public interface INodeResultListener {
        void onNodeResult(NodeInfo nodeInfo);
    }

    public interface INodeSetResultListener {
        void onNodeSetResult(boolean z);
    }

    public interface INodesResultListener {
        void onNodesResult(Map<Class, NodeInfo> map);
    }

    public interface NodeExists {
        void onNode(boolean z);
    }

    public static void waitMs(int waitTimeMS) {
        try {
            Thread.sleep((long) waitTimeMS);
        } catch (InterruptedException e1) {
            ThrowableExtension.printStackTrace(e1);
        }
    }

    public static void waitDefaultMs() {
        waitMs(FsComponentsConfig.MILLISECONDS_TO_WAIT_BETWEEN_NODE_SET);
    }

    public static String getHumanReadableSSID(String ssid) {
        byte[] ssidBytes;
        if (!TextUtils.isEmpty(ssid) && (ssidBytes = base16.fromString(ssid)) != null) {
            return new String(ssidBytes);
        }
        return "";
    }

    public static byte[] encryptPassphrase(String txtToEncrypt, String rsaPubKey) throws IllegalBlockSizeException, BadPaddingException, InvalidKeyException, NoSuchAlgorithmException, InvalidKeySpecException, NoSuchPaddingException {
        Cipher cipher = Cipher.getInstance("RSA/2/PKCS1Padding");
        cipher.init(1, generatePublicKey(rsaPubKey));
        return cipher.doFinal(txtToEncrypt.getBytes());
    }

    public static RSAPublicKey generatePublicKey(String publicKey) throws NoSuchAlgorithmException, InvalidKeySpecException {
        String[] keyParts = publicKey.split(":");
        String exp = keyParts[0];
        return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(new BigInteger(keyParts[1], 16), new BigInteger(exp, 16)));
    }

    public static String getBase16(byte[] valueBytes) {
        return base16.toString(valueBytes);
    }

    public static long getIPNumericValue(String ipAddress) {
        long ipAddr = 0;
        int shiftValue = 24;
        try {
            for (String part : ipAddress.split("\\.")) {
                ipAddr += ((long) Integer.valueOf(part).intValue()) << shiftValue;
                shiftValue -= 8;
            }
            return ipAddr;
        } catch (Exception e) {
            return 0;
        }
    }

    public static int convertPercentVolumeToRadioVolume(int volume, long volSteps) {
        return (int) (0.5f + ((((float) volume) / 100.0f) * ((float) (volSteps - 1))));
    }

    public static int convertValueToPercent(long volume, long volSteps) {
        return (int) ((((float) volume) / ((float) (volSteps - 1))) * 100.0f);
    }

    public static void getNodeFromRadioAsync(Radio radio, Class nodeType, final INodeResultListener listener) {
        radio.getNode(nodeType, false, true, new IGetNodeCallback() {
            public void getNodeResult(NodeInfo node) {
                if (listener != null) {
                    listener.onNodeResult(node);
                }
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                if (listener != null) {
                    listener.onNodeResult((NodeInfo) null);
                }
                if (error.getFSStatus() == ErrorResponse.FSStatusCode.FS_NODE_DOES_NOT_EXIST) {
                    FsLogger.log("node not exists: " + nodeType.getName());
                }
            }
        });
    }

    public static void fsNodeExists(Radio radio, Class nodeType, final NodeExists listener) {
        radio.getNode(nodeType, false, true, new IGetNodeCallback() {
            public void getNodeResult(NodeInfo node) {
                if (listener != null) {
                    listener.onNode(true);
                }
            }

            public void getNodeError(Class nodeType, NodeErrorResponse error) {
                if (listener != null) {
                    FsLogger.log("node not exists: " + nodeType.getName());
                    listener.onNode(error.getFSStatus() != ErrorResponse.FSStatusCode.FS_NODE_DOES_NOT_EXIST);
                }
            }
        });
    }

    public static void setNodeToRadioAsync(Radio radio, NodeInfo node, final INodeSetResultListener listener) {
        radio.setNode(node, false, new ISetNodeCallback() {
            public void setNodeSuccess(NodeInfo node) {
                if (listener != null) {
                    listener.onNodeSetResult(true);
                }
            }

            public void setNodeError(NodeInfo node, NodeErrorResponse error) {
                if (listener != null) {
                    listener.onNodeSetResult(false);
                }
            }
        });
    }

    public static void getNodesFromRadioAsync(Radio radio, Class[] nodes, boolean forceUncached, final INodesResultListener listener) {
        radio.getNodes(nodes, false, forceUncached, new IGetNodesCallback() {
            public void onResult(Map<Class, NodeResponse> nodeResponses) {
                Map<Class, NodeInfo> nodes = new HashMap<>();
                for (Class key : nodeResponses.keySet()) {
                    NodeResponse response = nodeResponses.get(key);
                    if (response.mType == NodeResponse.NodeResponseType.NODE) {
                        nodes.put(key, response.mNodeInfo);
                    } else {
                        FsLogger.log("GetNodesResult: Error " + key + " " + response.mError, LogLevel.Error);
                    }
                }
                if (listener != null) {
                    listener.onNodesResult(nodes);
                }
            }
        });
    }

    public static void getNodesFromRadio(Radio radio, Class[] nodes, boolean sync, boolean forceUncached, final INodesResultListener listener) {
        radio.getNodes(nodes, sync, forceUncached, new IGetNodesCallback() {
            public void onResult(Map<Class, NodeResponse> nodeResponses) {
                Map<Class, NodeInfo> nodes = new HashMap<>();
                for (Class key : nodeResponses.keySet()) {
                    NodeResponse response = nodeResponses.get(key);
                    if (response.mType == NodeResponse.NodeResponseType.NODE) {
                        nodes.put(key, response.mNodeInfo);
                    } else {
                        FsLogger.log("GetNodesResult: Error " + key + " " + response.mError, LogLevel.Error);
                    }
                }
                if (listener != null) {
                    listener.onNodesResult(nodes);
                }
            }
        });
    }

    public static void getListNodeItems(Radio radio, Class nodeClass, boolean synchronous, IListNodeListener listener) {
        getListNodeItems(radio, nodeClass, -1, 65536, synchronous, listener);
    }

    public static void getListNodeItems(Radio radio, Class nodeClass, int startIdx, int maxItems, boolean synchronous, IListNodeListener listener) {
        new ListNodeCallback(radio, nodeClass, startIdx, maxItems, synchronous, listener).startRetrieve();
    }
}
