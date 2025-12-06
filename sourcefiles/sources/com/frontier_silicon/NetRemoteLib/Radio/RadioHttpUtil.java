package com.frontier_silicon.NetRemoteLib.Radio;

import android.text.TextUtils;
import com.frontier_silicon.NetRemoteLib.NetRemote;
import com.frontier_silicon.NetRemoteLib.Node.NodeDefs;
import com.frontier_silicon.NetRemoteLib.Node.NodeInfo;
import com.frontier_silicon.NetRemoteLib.Radio.ErrorResponse;
import com.frontier_silicon.NetRemoteLib.Radio.TransportErrorDetail;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.apache.commons.io.IOUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class RadioHttpUtil {
    public static String formAccessUrl(String apiBase, String pin, String method, String sessionId, String extraQueryParameters) {
        if (extraQueryParameters.length() > 0) {
            extraQueryParameters = "&" + extraQueryParameters;
        }
        if (TextUtils.isEmpty(sessionId)) {
            return apiBase + "/" + method + "?pin=" + pin + extraQueryParameters;
        }
        return apiBase + "/" + method + "?pin=" + pin + "&sid=" + sessionId + extraQueryParameters;
    }

    public static String formAccessUrl(String apiBase, String pin, String method, String sessionId) {
        return formAccessUrl(apiBase, pin, method, sessionId, "");
    }

    public static URI formImageUrl(String apiBase, String iconURL) {
        if (iconURL == null) {
            return null;
        }
        try {
            return new URI(apiBase + iconURL);
        } catch (URISyntaxException e) {
            ThrowableExtension.printStackTrace(e);
            return null;
        }
    }

    public static void sendToLog(String url, String data) {
        NetRemote.log(LogLevel.Info, "Response for " + url + IOUtils.LINE_SEPARATOR_UNIX + data);
    }

    public static Document getDocument(String response) {
        DocumentBuilder db = null;
        try {
            db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            return db.parse(new ByteArrayInputStream(response.getBytes("UTF-8")));
        } catch (ParserConfigurationException e) {
            ThrowableExtension.printStackTrace(e);
        } catch (SAXException e2) {
            ThrowableExtension.printStackTrace(e2);
        } catch (UnsupportedEncodingException e3) {
            ThrowableExtension.printStackTrace(e3);
        } catch (IOException e4) {
            ThrowableExtension.printStackTrace(e4);
        }
        return db.newDocument();
    }

    public static Document getDocument(InputStream inputStream) {
        DocumentBuilder db = null;
        try {
            db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            return db.parse(inputStream);
        } catch (ParserConfigurationException e) {
            ThrowableExtension.printStackTrace(e);
        } catch (SAXException e2) {
            ThrowableExtension.printStackTrace(e2);
        } catch (UnsupportedEncodingException e3) {
            ThrowableExtension.printStackTrace(e3);
        } catch (IOException e4) {
            ThrowableExtension.printStackTrace(e4);
        }
        return db.newDocument();
    }

    public static ErrorResponse.FSStatusCode getStatus(Document doc) {
        NodeList nodes = doc.getElementsByTagName("status");
        if (nodes.getLength() == 1) {
            try {
                return ErrorResponse.FSStatusCode.valueOf(nodes.item(0).getFirstChild().getNodeValue());
            } catch (Exception e) {
            }
        }
        return ErrorResponse.FSStatusCode.FS_PARSE_FAIL;
    }

    public static ErrorResponse.FSStatusCode getStatus(Document doc, Boolean checkFsApiResponse) {
        if (checkFsApiResponse.booleanValue()) {
            Node firstNode = doc.getFirstChild();
            if (firstNode == null) {
                return ErrorResponse.FSStatusCode.FS_PARSE_FAIL;
            }
            if (!firstNode.getNodeName().equals("fsapiResponse")) {
                return ErrorResponse.FSStatusCode.FS_PARSE_FAIL;
            }
        }
        return getStatus(doc);
    }

    public static ErrorResponse.FSStatusCode getStatusCodeFromXML(Node node) {
        ErrorResponse.FSStatusCode status = ErrorResponse.FSStatusCode.FS_PARSE_FAIL;
        NodeList children = node.getChildNodes();
        for (int idx = 0; idx < children.getLength(); idx++) {
            Node child = children.item(idx);
            String name = child.getNodeName();
            if (!TextUtils.isEmpty(name) && name.equalsIgnoreCase("status")) {
                try {
                    status = ErrorResponse.FSStatusCode.valueOf(child.getFirstChild().getNodeValue());
                } catch (Exception e) {
                }
            }
        }
        return status;
    }

    public static String getNodeNameFromXML(Node node) {
        String nodeName = null;
        NodeList children = node.getChildNodes();
        for (int idx = 0; idx < children.getLength(); idx++) {
            Node child = children.item(idx);
            String name = child.getNodeName();
            if (!TextUtils.isEmpty(name) && name.equalsIgnoreCase("node")) {
                try {
                    nodeName = child.getFirstChild().getNodeValue();
                } catch (Exception e) {
                }
            }
        }
        return nodeName;
    }

    public static Node getNodeValueFromXML(Node node) {
        Node value = null;
        NodeList children = node.getChildNodes();
        for (int idx = 0; idx < children.getLength(); idx++) {
            Node child = children.item(idx);
            String name = child.getNodeName();
            if (!TextUtils.isEmpty(name) && name.equalsIgnoreCase("value")) {
                value = child;
            }
        }
        return value;
    }

    public static Class getNodeTypeClass(Class[] nodeTypes, String nodeName) {
        for (int i = 0; i < nodeTypes.length; i++) {
            if (!TextUtils.isEmpty(nodeName) && nodeName.equalsIgnoreCase(NodeDefs.Instance().GetNodeName(nodeTypes[i]))) {
                return nodeTypes[i];
            }
        }
        return null;
    }

    public static NodeInfo getNodeInfo(NodeInfo[] nodes, String nodeName) {
        for (int i = 0; i < nodes.length; i++) {
            if (!TextUtils.isEmpty(nodeName) && nodeName.equalsIgnoreCase(nodes[i].getName())) {
                return nodes[i];
            }
        }
        return null;
    }

    public static ErrorResponse getErrorBasedOnHttpCode(int httpStatusCode, boolean connectionRequest) {
        ErrorResponse.ErrorCode errorCode = ErrorResponse.ErrorCode.NetworkProblem;
        TransportErrorDetail errorDetail = new TransportErrorDetail(TransportErrorDetail.ErrorCode.ConnectionError, false);
        if (httpStatusCode == 403) {
            errorDetail.Error = TransportErrorDetail.ErrorCode.PinError;
            errorDetail.UnderlyingConnectionFatallyErrored = true;
        } else if (httpStatusCode == 404) {
            errorDetail.Error = TransportErrorDetail.ErrorCode.InvalidSession;
            errorDetail.UnderlyingConnectionFatallyErrored = true;
            errorCode = ErrorResponse.ErrorCode.InvalidSession;
        }
        if (connectionRequest) {
            return new ConnectionErrorResponse(false, errorCode, (ErrorResponse.FSStatusCode) null, errorDetail);
        }
        return new NodeErrorResponse(false, errorCode, (ErrorResponse.FSStatusCode) null, errorDetail);
    }

    public static ErrorResponse getTimeoutError(boolean connectionRequest, RadioHttp radioHttp) {
        if (!connectionRequest) {
            return new NodeErrorResponse(false, ErrorResponse.ErrorCode.NetworkTimeout, (ErrorResponse.FSStatusCode) null, radioHttp.getTimeoutTransportError());
        }
        return new ConnectionErrorResponse(false, ErrorResponse.ErrorCode.NetworkTimeout, (ErrorResponse.FSStatusCode) null, new TransportErrorDetail(TransportErrorDetail.ErrorCode.ConnectionError, true));
    }

    public static ErrorResponse getNetworkError(boolean connectionRequest, RadioHttp radioHttp) {
        if (!connectionRequest) {
            return new NodeErrorResponse(false, ErrorResponse.ErrorCode.NetworkProblem, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null);
        }
        return new ConnectionErrorResponse(false, ErrorResponse.ErrorCode.NetworkProblem, (ErrorResponse.FSStatusCode) null, new TransportErrorDetail(TransportErrorDetail.ErrorCode.ConnectionError, true));
    }

    public static ErrorResponse getGenericError(boolean connectionRequest) {
        if (connectionRequest) {
            return new ConnectionErrorResponse(false, ErrorResponse.ErrorCode.Error, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null);
        }
        return new NodeErrorResponse(false, ErrorResponse.ErrorCode.Error, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null);
    }

    public static ErrorResponse getParseError(boolean connectionRequest) {
        if (connectionRequest) {
            return new ConnectionErrorResponse(false, ErrorResponse.ErrorCode.ParseError, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null);
        }
        return new NodeErrorResponse(false, ErrorResponse.ErrorCode.ParseError, (ErrorResponse.FSStatusCode) null, (TransportErrorDetail) null);
    }

    public static NodeErrorResponse getNodeDoesNotExistError() {
        return new NodeErrorResponse(false, ErrorResponse.ErrorCode.FS_Error, ErrorResponse.FSStatusCode.FS_NODE_DOES_NOT_EXIST, (TransportErrorDetail) null);
    }
}
