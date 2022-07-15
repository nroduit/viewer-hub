package org.weasis.manager.back.util;

import java.net.InetAddress;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import javax.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//TODO: to test or refactor
public class InetUtil {

	private static final Logger LOGGER = LoggerFactory.getLogger(InetUtil.class);

	private InetUtil() {
	}

	private static Function<String, Optional<String>> optionalValidParam = str -> Optional.ofNullable(str)
			.map(String::trim).filter(s -> !(s.isEmpty()));

	// public static final BiFunction<ServerHttpRequest, String, Optional<String>>
	// optionalRequestParam =
	// (req, param) ->
	// optionalValidParam.apply(req.getQueryParams().get(param).stream().findFirst().orElseThrow());

	public static final BiFunction<HttpServletRequest, String, Optional<String>> optionalRequestParam = (req,
			param) -> optionalValidParam.apply(req.getParameter(param));

	// public static final BiFunction<HttpServletRequest, String, String> requestParam =
	// (req, param) -> optionalRequestParam.apply(req, param).orElse(null);

	//////////////////////////////////////////////////////////////////////////////

	/**
	 * Returns HostName resolved from request parameter value if present or from request
	 * caller ipAddress
	 *
	 * @see {@link #getClientIpAddr(HttpServletRequest)} <br>
	 * {@link #getClientHostFromAddr(String)}
	 * @param requestHostParameterName
	 * @param request
	 * @return <b>hostName</b> or <b>null</b> if host cannot be resolved.
	 */
	// public static String getClientHost(ServerHttpRequest request, String
	// requestHostParameterName) {
	// return getClientHost(request, optionalRequestParam.apply(request,
	// requestHostParameterName));
	// }
	public static String getClientHost(HttpServletRequest request, String requestHostParameterName) {
		return getClientHost(request, optionalRequestParam.apply(request, requestHostParameterName));
	}

	/**
	 * Returns HostName resolved from host parameter (can be literal IP address) or from
	 * request caller ipAddress <br>
	 *
	 * @note when host parameter is not given, client is supposed to be the caller
	 *
	 * @see {@link #getClientIpAddr(HttpServletRequest)} <br>
	 * {@link #getClientHostFromAddr(String)}
	 * @param request
	 * @param optHostAddr
	 * @return <b>hostName</b> or <b>null</b> if host cannot be resolved.
	 */
	// public static String getClientHost(ServerHttpRequest request, Optional<String>
	// optHostAddr) {
	// return getClientHost(request, optHostAddr, null);
	// }
	public static String getClientHost(HttpServletRequest request, Optional<String> optHostAddr) {
		return getClientHost(request, optHostAddr, null);
	}

	/**
	 * @see {@link #getClientHost(HttpServletRequest,Optional)} <br>
	 */
	// public static String getClientHost(ServerHttpRequest request, Optional<String>
	// optHostAddr, String bypass) {
	// return optHostAddr.isPresent() ? getClientHostFromAddr(optHostAddr.get(), bypass)
	// : getClientHostFromRequest(request);
	// }
	public static String getClientHost(HttpServletRequest request, Optional<String> optHostAddr, String bypass) {
		return optHostAddr.isPresent() ? getClientHostFromAddr(optHostAddr.get(), bypass)
				: getClientHostFromRequest(request);
	}

	/**
	 * Returns HostName from request remote ipAddress
	 *
	 * @see {@link #getClientIpAddr(HttpServletRequest)} <br>
	 * {@link #getClientHostFromAddr(String)}
	 * @param request
	 * @return <b>hostName</b> or <b>null</b> if host cannot be resolved.
	 */
	// public static String getClientHostFromRequest(ServerHttpRequest request) {
	// return getClientHostFromAddr(getClientIpAddr(request));
	// }
	public static String getClientHostFromRequest(HttpServletRequest request) {
		return getClientHostFromAddr(getClientIpAddr(request));
	}

	/**
	 * Returns original Internet Protocol (IP) address of the client or last proxy that
	 * sent the request even if behind a proxy or a load balancer.
	 *
	 * @see <a href=
	 * "http://stackoverflow.com/questions/4678797/how-do-i-get-the-remote-address-of-a-client-in-servlet">...</a>
	 * @param request
	 * @return <b>non null</b> client IP address
	 */
	@SuppressWarnings("unchecked")
	// public static String getClientIpAddr(ServerHttpRequest request) {
	// // TODO to test and refactor
	// Objects.requireNonNull(request, "ServerHttpRequest cannot be null");
	////
	// String clientIP = null;
	// HttpHeaders headers = request.getHeaders();
	// for (String header : IP_HEADERS) {
	// List<String> remoteAddr = headers.get(header);
	// if (remoteAddr != null) {
	// // get the last element
	// clientIP = remoteAddr.stream().reduce((f, s) -> s).orElse(null);
	// if (!(isEmpty(clientIP))) {
	// LOGGER.debug("Client IP is read from Request Header {} with [{}]", header,
	// clientIP);
	// break;
	// }
	// }
	// }
	// if (isEmpty(clientIP)) {
	// if(request.getRemoteAddress() != null && request.getRemoteAddress().getAddress() !=
	// null) {
	// clientIP = request.getRemoteAddress().getAddress().getHostAddress();
	// LOGGER.debug("Client IP is read from ServerHttpRequest Request [{}]", clientIP);
	// }
	// }
	// return clientIP;
	// }
	public static String getClientIpAddr(HttpServletRequest request) {
		Objects.requireNonNull(request, "HttpServletRequest cannot be null");

		String clientIP = null;
		Iterator<String> it = IP_HEADERS.iterator();
		while (it.hasNext()) {
			String header = it.next();
			Enumeration<String> remoteAddr = request.getHeaders(header);
			if (remoteAddr != null) {
				while (remoteAddr.hasMoreElements()) {
					clientIP = remoteAddr.nextElement(); // get the last element
				}
				if (!(isEmpty(clientIP))) {
					LOGGER.debug("Client IP is read from Request Header {} with [{}]", header, clientIP);
					break;
				}
			}
		}
		if (isEmpty(clientIP)) {
			clientIP = request.getRemoteAddr();
			LOGGER.debug("Client IP is read from HttpServlet Request [{}]", clientIP);
		}
		return clientIP;
	}

	private static final List<String> IP_HEADERS = Arrays.asList("X-Forwarded-For", "X_FORWARDED_FOR", "HTTP_CLIENT_IP",
			"HTTP_X_FORWARDED_FOR", "Proxy-Client-IP", "WL-Proxy-Client-IP");

	/**
	 * Returns HostName from DNS if correctly set on the OS by providing a remote lookup
	 * on literal IP address, if not, the reverse lookup from "host" file will be used
	 * instead. <br>
	 *
	 * Depending on the underlying system configuration best effort method is applied,
	 * meaning a simple textual representation of the IP address may be returned.
	 *
	 * If valid, the found hostName is returned without any unneeded SUFFIX part <br>
	 *
	 * @see {@link #removeFQDN(String)}
	 * @param addr as literal IP address (IPV4/IPV6) or hostName (even in fully qualified
	 * domain name form)
	 * @return <b>hostName</b> or <b>null</b> if host cannot be resolved or bypassed.<br>
	 */

	public static String getClientHostFromAddr(String addr) {
		return getClientHostFromAddr(addr, null);
	}

	/**
	 * @see {@link #getClientHostFromAddr(String)}
	 */
	public static String getClientHostFromAddr(String addr, String bypass) {

		if (isEmpty(addr) || addr.equalsIgnoreCase(bypass))
			return null; // avoids resolving localhost loopback interface when supplied
							// clientIP is null

		String clientHost = null;

		try {
			// If a literal IP address is supplied, only the validity of the address
			// format is checked.
			InetAddress inetAddress = InetAddress.getByName(addr);
			if (inetAddress.isLoopbackAddress())
				clientHost = InetAddress.getLocalHost().getCanonicalHostName();
			else
				clientHost = inetAddress.getCanonicalHostName();

		}
		catch (Exception e) {
			LOGGER.warn("Can't get CanonicalHostName from IP [{}] : {} ", addr, e.getLocalizedMessage());
		}

		if (!(isEmpty(clientHost))) {
			String clientHostFQDN = clientHost;
			clientHost = removeFQDN(clientHost);
			LOGGER.debug("Client HOST is [{}] with orginal FQDN form [{}]", clientHost, clientHostFQDN);
		}

		return clientHost;
	}

	/**
	 * Removes the fully qualified domain name suffix and HUG specific part <br>
	 *
	 * @note HUG {host-name} would always be like {litteral}-{number} (ex : pc-04295 or
	 * mac-0385)<br>
	 * But within HUG network, a HostName may also have a suffix like
	 * {host-name}-{literal.ip.adress.suffix} (ex : pc-04295-129195220186). This happened
	 * when through VPN, or after switching from wire network to wifi and vice versa. The
	 * trick allows to resolve HostName for the device even if 2 networks connections are
	 * simultaneously opened
	 * @param host
	 * @return <b>hostName</b> in its simplest form without any unneeded SUFFIX part
	 */
	private static String removeFQDN(String host) {

		if (isEmpty(host))
			return host;

		int index = host.indexOf('.');
		if (index != -1)
			host = host.substring(0, index); // get part before Domain Name

		int found = 0;
		index = -1;
		do {
			index = host.indexOf('-', index + 1);
			if (index < 0)
				return host;
			found++;
		}
		while (found < 2);

		return host.substring(0, index); // get part before second occurrence of DASH
	}

	//////////////////////////////////////////////////////////////////////////////

	private static boolean isEmpty(CharSequence cs) {
		return cs == null || cs.length() == 0;
	}

}
