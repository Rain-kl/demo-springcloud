package com.ryan.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import java.util.List;

@SpringBootTest
public class DiscoverTest {

    @Autowired
    DiscoveryClient discoveryClient;

    @Test
    public void discoverClientTest() {
        for(String serviceId : discoveryClient.getServices()) {
            System.out.println("Service ID: " + serviceId);
            List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
            for(ServiceInstance instance : instances) {
                System.out.println("Instance ID: " + instance.getInstanceId());
                System.out.println("Host: " + instance.getHost());
                System.out.println("Port: " + instance.getPort());
                System.out.println("URI: " + instance.getUri());
                System.out.println("Metadata: " + instance.getMetadata());
            }
        }

    }
}
