package com.studhelp.StudToSELL;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class StudToSellApplicationTests {

	@Test
	void contextLoads() {
	}

	public class TestConnexion {
		public static void main(String[] args) throws Exception {
			Class.forName("org.postgresql.Driver");
			System.out.println("Driver PostgreSQL chargé avec succès !");
		}
	}

}
