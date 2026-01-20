import Keycloak from "keycloak-js";

const keycloakConfig = {
    url: "http://localhost:8180/",
    realm: "collector-realm",
    clientId: "collector-client",
};

const keycloak = new Keycloak(keycloakConfig);

export default keycloak;