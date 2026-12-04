/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Red Hat Inc. and Hibernate Authors
 */
package org.hibernate.processor.ksp;

import com.google.devtools.ksp.symbol.KSNode;
import jakarta.annotation.Nullable;

import javax.lang.model.element.Element;
import java.lang.annotation.Annotation;
import java.lang.reflect.Array;

/**
 * Base of the {@link Element}s backed by KSP.
 * <p>
 * Reflective annotation access ({@link #getAnnotation(Class)}) is not supported:
 * the Hibernate processor reads annotations exclusively through mirrors.
 */
abstract class AbstractKspElement implements Element {

	protected final KspModel model;

	AbstractKspElement(KspModel model) {
		this.model = model;
	}

	/**
	 * The KSP symbol diagnostics about this element are reported against.
	 */
	abstract @Nullable KSNode node();

	@Override
	public <A extends Annotation> A getAnnotation(Class<A> annotationType) {
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <A extends Annotation> A[] getAnnotationsByType(Class<A> annotationType) {
		return (A[]) Array.newInstance( annotationType, 0 );
	}
}
