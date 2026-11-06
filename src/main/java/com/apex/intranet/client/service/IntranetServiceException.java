package com.apex.intranet.client.service;

import java.io.Serializable;

public class IntranetServiceException extends Exception implements Serializable {
    private static final long serialVersionUID = 1L;

    public IntranetServiceException() {
        super();
    }

    public IntranetServiceException(String message) {
        super(message);
    }
}
