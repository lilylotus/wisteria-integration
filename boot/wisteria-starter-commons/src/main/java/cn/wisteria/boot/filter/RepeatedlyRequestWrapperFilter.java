package cn.wisteria.boot.filter;

import jakarta.servlet.*;
import org.springframework.core.Ordered;

import java.io.IOException;

//@WebFilter(filterName = "RepeatedlyRequestWrapperFilter", urlPatterns = {"/*"})
public class RepeatedlyRequestWrapperFilter implements Filter, Ordered {

    @Override
    public int getOrder() {
        return FilterOrderConstant.REPEATEDLY_REQUEST.getOrder();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        RepeatableReadRequestWrapper wrapper = new RepeatableReadRequestWrapper(request, response);
        chain.doFilter(wrapper, response);
    }

}
