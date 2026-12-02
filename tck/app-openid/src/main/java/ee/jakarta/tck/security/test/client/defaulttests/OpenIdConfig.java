/*
 * Copyright (c) 2021, 2022 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 */
package ee.jakarta.tck.security.test.client.defaulttests;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import ee.jakarta.tck.security.test.server.OidcProvider;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Named
@Dependent
public class OpenIdConfig {

    public static final String OPEN_ID_CONFIG_PROPERTIES = "/openIdConfig.properties";
    public static final String REDIRECT_URI = "redirectURI";
    public static final String CLIENT_ID = "clientId";
    public static final String CLIENT_SECRET = "clientSecret";

    /**
     * The request parameter with which a test passes the OpenID Provider's URI
     * to the client, as it gets it from Arquillian for the provider's
     * deployment, which may run on a server of its own.
     */
    public static final String PROVIDER_URI = "providerURI";

    private Properties config;

    @Inject
    private HttpServletRequest request;

    @PostConstruct
    public void init() {
        config = new Properties();

        InputStream configFile = OpenIdConfig.class.getResourceAsStream(OPEN_ID_CONFIG_PROPERTIES);
        if (configFile != null) {
            try {
                config.load(configFile);
            } catch (IOException e) {
                throw new IllegalStateException("Could not load OpenIdConfig");
            }
        }
    }

    public String getRedirectURI() {
        if (config.containsKey(REDIRECT_URI)) {
            return config.getProperty(REDIRECT_URI);
        }
        return "${baseURL}/Callback";
    }

    public String getClientId() {
        if (config.containsKey(CLIENT_ID)) {
            return config.getProperty(CLIENT_ID);
        }

        return OidcProvider.CLIENT_ID_VALUE;
    }

    public String getClientSecret() {
        if (config.containsKey(CLIENT_SECRET)) {
            return config.getProperty(CLIENT_SECRET);
        }

        return OidcProvider.CLIENT_SECRET_VALUE;
    }

    /**
     * The OpenID Provider's URI: the one a test passed as the
     * {@value #PROVIDER_URI} request parameter, which the session keeps for
     * the rest of the authentication, as the provider's redirect back to the
     * client's callback doesn't carry it. Without one, the provider's
     * deployment is taken to run on the same server as the client.
     */
    public String getProviderURI() {
        String providerURI = request.getParameter(PROVIDER_URI);
        if (providerURI != null) {
            request.getSession().setAttribute(PROVIDER_URI, providerURI);
            return providerURI;
        }

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(PROVIDER_URI) != null) {
            return (String) session.getAttribute(PROVIDER_URI);
        }

        return "http://" + request.getServerName() + ":" + request.getServerPort()
                + "/openid-server/webresources/oidc-provider-demo";
    }
}
