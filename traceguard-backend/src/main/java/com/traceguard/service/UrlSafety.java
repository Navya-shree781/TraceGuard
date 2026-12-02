package com.traceguard.service;

import org.springframework.stereotype.Component;
import java.net.*;
import java.util.Locale;

@Component
public class UrlSafety {
    public URI validate(String raw) {
        try {
            URI uri = URI.create(raw.trim()).normalize();
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if (!scheme.equals("http") && !scheme.equals("https"))
                throw new IllegalArgumentException("Only HTTP and HTTPS URLs are allowed.");
            if (uri.getHost() == null || uri.getUserInfo() != null)
                throw new IllegalArgumentException("Enter a valid public URL without embedded credentials.");
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            if (host.equals("localhost") || host.endsWith(".localhost") || host.endsWith(".local"))
                throw new IllegalArgumentException("Local and private network hosts are not allowed.");
            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress() ||
                    address.isLinkLocalAddress() || address.isSiteLocalAddress() ||
                    address.isMulticastAddress())
                    throw new IllegalArgumentException("Private or local network addresses are not allowed.");
            }
            return uri;
        } catch (UnknownHostException | IllegalArgumentException ex) {
            if (ex instanceof IllegalArgumentException iae) throw iae;
            throw new IllegalArgumentException("The host could not be resolved.");
        }
    }
}
