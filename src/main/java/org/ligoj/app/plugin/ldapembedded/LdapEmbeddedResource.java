package org.ligoj.app.plugin.ldapembedded;

import java.util.Arrays;
import java.util.List;

import jakarta.annotation.PostConstruct;

import org.ligoj.app.model.Node;
import org.ligoj.app.model.ParameterValue;
import org.ligoj.app.plugin.id.dao.CacheCopyStateRepository;
import org.ligoj.app.plugin.id.model.ContainerScope;
import org.ligoj.bootstrap.core.plugin.FeaturePlugin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * A feature adding an embedded server node for LDAP.
 */
@Component
public class LdapEmbeddedResource implements FeaturePlugin {

	@Autowired
	private CacheCopyStateRepository stateRepository;

	@Override
	public String getKey() {
		return "service:id:ldap:embedded";
	}

	@Override
	public List<Class<?>> getInstalledEntities() {
		// Add node configuration during the installation
		return Arrays.asList(Node.class, ParameterValue.class, ContainerScope.class);
	}

	/**
	 * Forget the database copy of the identity data of this node: the embedded directory is imported again from its
	 * LDIF at each start, so the copy of a previous run does not describe it, and the first access reads it.
	 */
	@PostConstruct
	public void forgetCopy() {
		stateRepository.deleteById(getKey());
	}

}
