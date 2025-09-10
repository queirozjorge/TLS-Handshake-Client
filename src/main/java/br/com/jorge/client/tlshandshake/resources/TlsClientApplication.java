package br.com.jorge.client.tlshandshake.resources;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.net.ssl.*;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyStore;
import java.time.Duration;

@RestController
@RequestMapping("execute")
public class TlsClientApplication {

    private final HttpClient client;

    public TlsClientApplication() throws Exception {
        // Carregar truststore do client
        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        try (InputStream is = new ClassPathResource("client.truststore.p12").getInputStream()) {
            trustStore.load(is, "changeit".toCharArray());
        }

        TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        tmf.init(trustStore);

        // Criar SSLContext com truststore
        SSLContext sslContext = SSLContext.getInstance("TLSv1.3");
        sslContext.init(null, tmf.getTrustManagers(), null);

        // Criar HttpClient reutilizável
        this.client = HttpClient.newBuilder()
                .sslContext(sslContext)
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofMinutes(1))
                .build();
    }

    @PostMapping("hello")
    public void executeHelloHandshake() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI("https://localhost:8443/hello"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Resposta do servidor: " + response.body());

        HttpResponse<String> response2 = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("Requisição status: " + response2.statusCode());
    }
}
