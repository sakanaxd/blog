package dev.sakana.blog.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Credentials for the single Author account, used only to create it on first start. */
@ConfigurationProperties("blog.author")
record AuthorProperties(String username, String password) {
}
