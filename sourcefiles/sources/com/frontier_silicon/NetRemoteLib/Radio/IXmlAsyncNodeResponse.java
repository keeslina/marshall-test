package com.frontier_silicon.NetRemoteLib.Radio;

import org.w3c.dom.Document;

interface IXmlAsyncNodeResponse {
    void onErrorResponse(ErrorResponse errorResponse);

    void onResponse(Document document);
}
