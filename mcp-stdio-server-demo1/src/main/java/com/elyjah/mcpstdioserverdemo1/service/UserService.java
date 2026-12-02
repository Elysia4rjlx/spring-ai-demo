package com.elyjah.mcpstdioserverdemo1.service;


import com.elyjah.mcpstdioserverdemo1.domain.UserInfo;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    static Map<String, UserInfo> map = new HashMap<>();

    static {
        map.put("zhangsan", new UserInfo("zhangsan", 18, "男", "北京"));
        map.put("lisi", new UserInfo("lisi", 19, "男", "上海"));
        map.put("wangwu", new UserInfo("wangwu", 20, "女", "广州"));
        map.put("zhaoliu", new UserInfo("zhaoliu", 21, "女", "深圳"));
        map.put("sunqi", new UserInfo("sunqi", 22, "男", "西安"));
        map.put("zhouba", new UserInfo("zhouba", 23, "女", "天津"));
    }

    @Tool(description = "根据用户的姓名，获取用户信息")
    public String getUserInfoByName(String name) {
        if (map.containsKey(name)) {
            return map.get(name).toString();
        }
        return "未查询到用户信息";
    }
}