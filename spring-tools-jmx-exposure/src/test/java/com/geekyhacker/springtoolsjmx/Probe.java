package com.geekyhacker.springtoolsjmx;

public class Probe implements ProbeMBean {

    @Override
    public String whoAmI() {
        return "anonymous client reached the MBean";
    }
}
