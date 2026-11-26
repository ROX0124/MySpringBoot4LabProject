package com.inspirecamp7.myspringboot4lab.config;

import lombok.Getter;
import lombok.Builder;
import lombok.ToString;

@Getter
@Builder
@ToString
public class MyEnvironment {

    private String mode;

}