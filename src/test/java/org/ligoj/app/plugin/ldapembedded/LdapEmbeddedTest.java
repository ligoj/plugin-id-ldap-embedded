package org.ligoj.app.plugin.ldapembedded;

import java.time.Instant;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.ligoj.app.AbstractAppTest;
import org.ligoj.app.model.Node;
import org.ligoj.app.model.ParameterValue;
import org.ligoj.app.plugin.id.dao.CacheCopyStateRepository;
import org.ligoj.app.plugin.id.model.CacheCopyState;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Test class of {@link LdapEmbeddedResource}
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = {"classpath:/META-INF/spring/application-context-test.xml","classpath:/META-INF/spring/business-context.xml"})
@Rollback
@Transactional
class LdapEmbeddedTest extends AbstractAppTest {

	@Autowired
	private LdapEmbeddedResource resource;

	@Autowired
	private CacheCopyStateRepository stateRepository;

	@Test
	void getKey() {
		Assertions.assertEquals("service:id:ldap:embedded", resource.getKey());
	}

	@Test
	void getInstalledEntities() {
		Assertions.assertTrue(resource.getInstalledEntities().contains(Node.class));
		Assertions.assertTrue(resource.getInstalledEntities().contains(ParameterValue.class));
	}

	private void newState(final String node) {
		final var state = new CacheCopyState();
		state.setId(node);
		state.setLastFullRead(Instant.now());
		state.setFingerprint("fingerprint");
		stateRepository.saveAndFlush(state);
	}

	/**
	 * The embedded directory is imported again at each start: the database copy of its previous run is forgotten,
	 * the copy of another node is kept.
	 */
	@Test
	void forgetCopy() {
		newState("service:id:ldap:embedded");
		newState("service:id:ldap:other");
		resource.forgetCopy();
		Assertions.assertTrue(stateRepository.findById("service:id:ldap:embedded").isEmpty());
		Assertions.assertTrue(stateRepository.findById("service:id:ldap:other").isPresent());
	}

	@Test
	void forgetNoCopy() {
		resource.forgetCopy();
		Assertions.assertEquals(0, stateRepository.count());
	}
}
