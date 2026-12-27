/**
 * Copyright (c) 2026 Data In Motion and others.
 * All rights reserved.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     Data In Motion - initial API and implementation
 */
package org.eclipse.fennec.model.atlas.rest.tests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.eclipse.fennec.model.atlas.rest.tests.helper.TestAnnotations.ParentScopeServiceSetup;
import org.junit.jupiter.api.Test;
import org.osgi.framework.BundleContext;
import org.osgi.test.common.annotation.InjectBundleContext;

import jakarta.ws.rs.core.Response;

/**
 * The OpenAPI description lists the resources of the whiteboard, whichever Jakarta REST
 * implementation serves them.
 */
public class OpenApiResourceTest extends AbstractRestTest {

	@Test
	@ParentScopeServiceSetup
	public void theJsonDescriptionListsTheResources(@InjectBundleContext BundleContext context) throws Exception {
		assertDescribesTheResources(context, "openapi.json", "application/json");
	}

	@Test
	@ParentScopeServiceSetup
	public void theYamlDescriptionListsTheResources(@InjectBundleContext BundleContext context) throws Exception {
		assertDescribesTheResources(context, "openapi.yaml", "application/yaml");
	}

	private void assertDescribesTheResources(BundleContext context, String path, String mediaType) throws Exception {
		ensureResourceAvailability(context);
		Response response = baseTarget().path(path).request(mediaType).get();
		assertStatus(200, response, path + " should be served");
		String description = response.readEntity(String.class);
		for (String resource : new String[] { "/scopes", "/{scopeName}/schema",
				"/{scopeName}/registries/{registryName}" }) {
			assertTrue(description.contains(resource), path + " should describe " + resource + ": " + description);
		}
	}

	@Override
	String getResourceName() {
		return "OpenApiResource";
	}
}
