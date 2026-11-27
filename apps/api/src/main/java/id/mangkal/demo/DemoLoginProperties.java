package id.mangkal.demo;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("mangkal.demo-login")
record DemoLoginProperties(boolean enabled) {}
