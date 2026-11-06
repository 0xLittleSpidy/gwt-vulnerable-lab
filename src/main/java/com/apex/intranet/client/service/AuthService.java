package com.apex.intranet.client.service;

import com.apex.intranet.client.dto.UserSessionDTO;
import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

@RemoteServiceRelativePath("authService")
public interface AuthService extends RemoteService {
    UserSessionDTO login(String username, String password) throws IllegalArgumentException;
    void logout();
    UserSessionDTO checkSession();
}
