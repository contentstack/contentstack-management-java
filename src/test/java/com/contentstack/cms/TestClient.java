package com.contentstack.cms;

import java.util.UUID;
import com.contentstack.cms.core.Util;
import com.contentstack.cms.stack.Stack;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;

public class TestClient {

    final static Dotenv env = Dotenv.configure().ignoreIfMissing().load();

    public final static String ORGANIZATION_UID = (env.get("organizationUid") != null) ? env.get("organizationUid")
            : "orgId999999999";
    public final static String AUTHTOKEN = (env.get("authToken") != null) ? env.get("authToken") : "auth999999999";
    public final static String USER_ID = (env.get("userId") != null) ? env.get("userId") : "c11e668e0295477f";
    public final static String OWNERSHIP = (env.get("ownershipToken") != null) ? env.get("ownershipToken")
            : "ownershipTokenId";
    public final static String API_KEY = (env.get("apiKey") != null) ? env.get("apiKey")
            : "blt" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    public final static String MANAGEMENT_TOKEN = (env.get("managementToken") != null) ? env.get("managementToken")
            : "managementToken99999999";

    public final static String DEV_HOST = (env.get("dev_host") != null) ? env.get("dev_host").trim() : "api.contentstack.io";
    public final static String REGION = (env.get("region") != null) ? env.get("region").trim() : "na";
    public final static String VARIANT_GROUP_UID = (env.get("variantGroupUid") != null) ? env.get("variantGroupUid")
            : "variantGroupUid99999999";

    /** Content type UID for entry-variant tests (default {@code blog}). */
    public static final String ENTRY_VARIANT_CONTENT_TYPE_UID =
            isBlank(env.get("entryVariantContentTypeUid")) ? "blog" : env.get("entryVariantContentTypeUid").trim();

    /** Stack branch for entry-variant tests (default {@code develop}). */
    public static final String ENTRY_VARIANT_BRANCH =
            isBlank(env.get("entryVariantBranch")) ? "develop" : env.get("entryVariantBranch").trim();

    /** Locale query param for entry-variant tests (default {@code en-us}). */
    public static final String ENTRY_VARIANT_LOCALE =
            isBlank(env.get("entryVariantLocale")) ? "en-us" : env.get("entryVariantLocale").trim();

    /** Login email for tests that log in with a real account (null when {@code EMAIL} is not set in {@code .env}). */
    public static final String EMAIL = env.get("EMAIL");

    /** Login password for tests that log in with a real account (null when {@code PASSWORD} is not set in {@code .env}). */
    public static final String PASSWORD = env.get("PASSWORD");

    /** MFA secret for accounts with two-factor on (null when {@code MFA_SECRET} is not set in {@code .env}). */
    public static final String MFA_SECRET = env.get("MFA_SECRET");

    /** {@code true} if {@code value} is null, empty, or whitespace-only. */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * {@code true} when {@code apiKey} / {@code managementToken} were not loaded from {@code .env} (defaults apply).
     */
    public static boolean isUsingDefaultStackCredentials() {
        return env.get("apiKey") == null || env.get("managementToken") == null;
    }

    /** {@code true} when {@code apiKey} is set to a non-blank value in {@code .env}. */
    public static boolean isApiKeyConfigured() {
        return !isBlank(env.get("apiKey"));
    }

    private static Contentstack instance;
    private static Stack stackInstance;

    private TestClient() {
        // Private constructor to prevent direct instantiation
    }

    public static Contentstack getClient() {
        if (instance == null) {
            synchronized (Contentstack.class) {
                if (instance == null) {
                    instance = new Contentstack.Builder()
                            .setAuthtoken(AUTHTOKEN)
                            .setHost(DEV_HOST)
                            .build();
                }
            }
        }
        return instance;
    }

    public static Contentstack getCustomClient() {
        if (instance == null) {
            synchronized (Contentstack.class) {
                if (instance == null) {
                    instance = new Contentstack.Builder()
                            .setAuthtoken(AUTHTOKEN)
                            .setConnectionPool(5, 400, TimeUnit.MILLISECONDS)
                            .setHost("kpm.***REMOVED***.io/path/another").build();
                }
            }
        }
        return instance;
    }

    public static void main(String[] args) {
        getCustomClient();
    }

    public static Stack getStack() {
        HashMap<String, Object> headers = new HashMap<>();
        headers.put(Util.API_KEY, API_KEY);
        headers.put(Util.AUTHORIZATION, MANAGEMENT_TOKEN);
        if (stackInstance == null) {
            synchronized (Stack.class) {
                if (stackInstance == null) {
                    stackInstance = new Contentstack.Builder()
                            .setAuthtoken(AUTHTOKEN)
                            .setHost(DEV_HOST)
                            .build()
                            .stack(headers);
                }
            }
        }
        return stackInstance;
    }

}
