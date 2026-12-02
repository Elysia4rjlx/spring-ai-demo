package com.elyjah.mcpstdioserverdemo1.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserInfo {
    private String name;
    private int age;
    private String sex;
    private String address;
}