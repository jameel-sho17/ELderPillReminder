package com.elsderremapp.remiapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;


@SpringBootApplication
@EnableScheduling
public class RemiappApplication {

	public static void main(String[] args) {
		SpringApplication.run(RemiappApplication.class, args);
		try{
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

			while (interfaces.hasMoreElements()) {

				NetworkInterface networkInterface = interfaces.nextElement();

				Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();

				while (addresses.hasMoreElements()) {

					InetAddress address = addresses.nextElement();

					if (!address.isLoopbackAddress() && address.getHostAddress().contains(".")) {

						System.out.println("Backend IP Address: http://" + address.getHostAddress() + ":8080");

					}
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}

	}
}
