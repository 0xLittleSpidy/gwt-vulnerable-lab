package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.UserSessionDTO;
import com.google.gwt.user.client.rpc.AsyncCallback;

public interface AuthServiceAsync {
    void login(String username, String password, AsyncCallback<UserSessionDTO> callback);
    void logout(AsyncCallback<Void> callback);
    void checkSession(AsyncCallback<UserSessionDTO> callback);
}
