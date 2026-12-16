/*
 * Copyright (c) 2012 - 2026 Data In Motion and others.
 * All rights reserved.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *      Data In Motion - initial API and implementation
 */
package org.eclipse.fennec.model.atlas.registry.impl;

/**
 * The service properties that offer the registry services to OSGi Remote Service Admin
 * (issue #403).
 *
 * <p>
 * Fennec Services (DDSR) implements RSA: a service carrying {@code service.exported.interfaces}
 * is exported by the topology manager, its contract is derived from the interface, announced to
 * the DDSR broker and served over the configuration type named in
 * {@code service.exported.configs}. The properties do nothing on their own. They take effect
 * only in a framework that runs the RSA bundles <em>and</em> holds their role configuration
 * ({@code org.eclipse.fennec.services.rsa.provider} with the broker's URL), which is
 * {@code ConfigurationPolicy.REQUIRE}. Without a configured broker there is no admin and nothing
 * is exported.
 * </p>
 *
 * <p>
 * The writer additionally asks for the {@code fennec.bearer} intent: RSA exports it only on a
 * node with a configured token issuer, and every call must then carry a token. A node without
 * an issuer refuses the export instead of serving the writer open. The reader is read-only and
 * exported without that requirement.
 * </p>
 */
final class RemoteExport {

	/** RSA: export every interface the service is registered under. */
	static final String EXPORTED_INTERFACES = "service.exported.interfaces=*";

	/** RSA: the configuration type, the DDSR REST flavor. */
	static final String EXPORTED_CONFIGS = "service.exported.configs=fennec.rest";

	/** RSA: callers must authenticate with a bearer token. */
	static final String EXPORTED_INTENTS_BEARER = "service.exported.intents=fennec.bearer";

	/** DDSR: the provider name the broker's catalogue shows instead of a generated one. */
	static final String PROVIDER_NAME = "ddsr.provider.name=model-atlas";

	/**
	 * DDSR: the version of the derived contract. It follows the exported package version of
	 * {@code org.eclipse.fennec.model.atlas.registry.api}.
	 */
	static final String CONTRACT_VERSION = "ddsr.contract.version=1.0.0";

	private RemoteExport() {
	}
}
