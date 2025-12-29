package com.wwj.code.ailpha.service.security;

import cn.hutool.core.util.IdUtil;

public class Test {
    public static void main(String[] args) {

        String string = IdUtil.getSnowflakeNextIdStr();
        System.out.println("workerId = " + string);




    }
}
