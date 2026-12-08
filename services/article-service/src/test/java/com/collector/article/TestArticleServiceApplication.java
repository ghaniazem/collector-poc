package com.collector.article;

import org.springframework.boot.SpringApplication;

public class TestArticleServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(ArticleServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
