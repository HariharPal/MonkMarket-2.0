package com.monkmarket.api_gateway.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.util.*;

public class HeaderMutatingRequest extends HttpServletRequestWrapper {
    private final Map<String, String> extraHeaders = new LinkedHashMap<>();

    public HeaderMutatingRequest(HttpServletRequest request){
        super(request);
    }

    public HeaderMutatingRequest withHeader(String name, String value){
        extraHeaders.put(name.toLowerCase(Locale.ROOT), value);
        return this;
    }


    @Override
    public String getHeader(String name){
        String lower= name.toLowerCase(Locale.ROOT);
        if(extraHeaders.containsKey(lower)) return extraHeaders.get(lower);
        return super.getHeader(name);
    }

    @Override
    public Enumeration<String> getHeaders(String name){
        String lower = name.toLowerCase(Locale.ROOT);
        if(extraHeaders.containsKey(lower)){
            return Collections.enumeration(List.of(extraHeaders.get(lower)));
        }

        return super.getHeaders(name);
    }

    @Override
    public Enumeration<String> getHeaderNames(){
        Set<String> names = new LinkedHashSet<>(extraHeaders.keySet());
        Enumeration<String> orignal = super.getHeaderNames();
        if(orignal != null){
            orignal.asIterator().forEachRemaining(names::add);
        }
        return Collections.enumeration(names);
    }
}
