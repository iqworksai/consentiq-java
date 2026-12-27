// Code generated from the ConsentIQ OpenAPI spec. DO NOT EDIT.

package ai.iqworks.consentiq.generated;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * One endpoint of the ConsentIQ server API.
 * @param path with {name} placeholders for its path parameters
 * @param idempotent true when the operation takes an Idempotency-Key header
 * @param auth "bearer" for a property API key, "signature" for a body signed with the endpoint's secret, or null
 */
public record Operation(
        String operationId,
        String method,
        String path,
        List<String> pathParams,
        List<String> queryParams,
        boolean idempotent,
        String auth,
        String requestBody,
        String response,
        List<Integer> successStatuses,
        List<String> errorCodes) {

    /** The path with each parameter percent-encoded as one path segment. Throws IllegalArgumentException when one is missing, empty, blank, "." or "..". */
    public String buildPath(Map<String, String> params) {
        String result = path;
        for (String name : pathParams) {
            String value = params == null ? null : params.get(name);
            if (value == null || value.isBlank() || value.equals(".") || value.equals("..")) throw new IllegalArgumentException(operationId + " needs the path parameter " + name);
            result = result.replace("{" + name + "}", URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20"));
        }
        return result;
    }
}
