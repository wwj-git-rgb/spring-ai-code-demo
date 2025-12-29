package com.wwj.code.start.exception;

import cn.hutool.core.util.ReUtil;
import cn.hutool.cron.pattern.CronPatternUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Test {
    public static void main(String[] args) {
        String a = "^dbapp_rules_(?<ver>v([^_{}]+))_AiLPHA\\.CDMS\\.(?<cdmsVersion>v\\d+(\\.\\d+)+)_\\d{12}\\.zip$";

        String b = "dbapp_rules_v5.4.0-QuanLianLu.test5_AiLPHA.CDMS.v2.4_202512151703.zip";
        String c = "dbapp_rules_v5.4.0-QuanLianLu-shaanXiBigDataQuanLianLu.test1_AiLPHA.CDMS.v2.4_202512101558.zip";

        boolean match = ReUtil.isMatch(a, c);
        System.out.println("match = " + match);

    }
}
