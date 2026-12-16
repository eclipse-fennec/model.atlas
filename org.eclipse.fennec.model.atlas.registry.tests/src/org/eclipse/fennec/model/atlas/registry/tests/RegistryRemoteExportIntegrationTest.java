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
package org.eclipse.fennec.model.atlas.registry.tests;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Map;

import org.eclipse.fennec.model.atlas.registry.api.RegistryReader;
import org.eclipse.fennec.model.atlas.registry.api.RegistryWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.service.component.runtime.ServiceComponentRuntime;
import org.osgi.service.component.runtime.dto.ComponentDescriptionDTO;
import org.osgi.test.common.annotation.InjectBundleContext;
import org.osgi.test.common.annotation.InjectService;
import org.osgi.test.junit5.context.BundleContextExtension;
import org.osgi.test.junit5.service.ServiceExtension;

/**
 * The registry services carry the properties that offer them to OSGi Remote Service Admin
 * (issue #403): Fennec Services (DDSR) exports a service that names
 * {@code service.exported.interfaces}, once a broker is configured.
 *
 * <p>
 * Read from the component descriptions, not from registered services: the properties are what
 * the bundle declares, and checking them must not depend on the scope services the components
 * wait for.
 * </p>
 */
@ExtendWith(BundleContextExtension.class)
@ExtendWith(ServiceExtension.class)
public class RegistryRemoteExportIntegrationTest {

	private static final String IMPL_BUNDLE = "org.eclipse.fennec.model.atlas.registry.impl";
	private static final String READER = "org.eclipse.fennec.model.atlas.registry.impl.RegistryReaderImpl";
	private static final String WRITER = "org.eclipse.fennec.model.atlas.registry.impl.RegistryWriterImpl";

	@Test
	void readerIsExportedOverRestWithoutAuthentication(@InjectBundleContext BundleContext context,
			@InjectService ServiceComponentRuntime scr) {
		ComponentDescriptionDTO reader = description(context, scr, READER);

		assertThat(reader.serviceInterfaces).containsExactly(RegistryReader.class.getName());
		assertThat(reader.properties)
				.containsEntry("service.exported.interfaces", "*")
				.containsEntry("service.exported.configs", "fennec.rest")
				.containsEntry("ddsr.provider.name", "model-atlas")
				.containsEntry("ddsr.contract.version", "1.0.0")
				.doesNotContainKey("service.exported.intents");
	}

	@Test
	void writerIsExportedOverRestOnlyForBearerCallers(@InjectBundleContext BundleContext context,
			@InjectService ServiceComponentRuntime scr) {
		ComponentDescriptionDTO writer = description(context, scr, WRITER);

		assertThat(writer.serviceInterfaces).containsExactly(RegistryWriter.class.getName());
		assertThat(writer.properties)
				.containsEntry("service.exported.interfaces", "*")
				.containsEntry("service.exported.configs", "fennec.rest")
				.containsEntry("ddsr.provider.name", "model-atlas")
				.containsEntry("ddsr.contract.version", "1.0.0");
		assertThat(values(writer.properties, "service.exported.intents")).containsExactly("fennec.bearer");
	}

	private static ComponentDescriptionDTO description(BundleContext context, ServiceComponentRuntime scr,
			String name) {
		Bundle impl = Arrays.stream(context.getBundles())
				.filter(b -> IMPL_BUNDLE.equals(b.getSymbolicName()))
				.findFirst()
				.orElseThrow(() -> new AssertionError(IMPL_BUNDLE + " is not installed"));
		ComponentDescriptionDTO description = scr.getComponentDescriptionDTO(impl, name);
		assertThat(description).as("component %s in %s", name, IMPL_BUNDLE).isNotNull();
		return description;
	}

	/** A property RSA reads as String+: a single string or an array of them. */
	private static String[] values(Map<String, Object> properties, String key) {
		Object value = properties.get(key);
		if (value instanceof String[] array) {
			return array;
		}
		return value == null ? new String[0] : new String[] { value.toString() };
	}
}
