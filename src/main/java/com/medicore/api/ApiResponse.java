package com.medicore.api;

import com.google.gson.JsonElement;

public class ApiResponse {

    public boolean     success;
    public String      message;
    public JsonElement data;

    public boolean    isSuccess() { return success; }
    public String     getMessage(){ return message != null ? message : ""; }
    public JsonElement getData()  { return data; }

    public boolean hasData() {
        return success && data != null && !data.isJsonNull();
    }

    @Override
    public String toString() {
        return "ApiResponse{success=" + success + ", message='" + message + "', data=" + data + "}";
    }
}