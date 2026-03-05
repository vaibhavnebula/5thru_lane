package com.a5thru.a5thrupaymentapp.models.response;

import java.util.List;

public class GetResponse<T> extends Response {
    public int totalCount;
    public List<T> items;
}
