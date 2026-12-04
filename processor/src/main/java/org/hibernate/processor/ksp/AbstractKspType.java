/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Red Hat Inc. and Hibernate Authors
 */
package org.hibernate.processor.ksp;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.type.TypeMirror;
import java.lang.annotation.Annotation;
import java.lang.reflect.Array;
import java.util.List;

/**
 * Base of the {@link TypeMirror}s backed by KSP. Type annotations are not modelled.
 * <p>
 * Equality is structural, based on the javac-compatible rendering, because the
 * processor occasionally keeps types in hash-based collections.
 */
abstract class AbstractKspType implements TypeMirror {

	@Override
	public List<? extends AnnotationMirror> getAnnotationMirrors() {
		return List.of();
	}

	@Override
	public <A extends Annotation> A getAnnotation(Class<A> annotationType) {
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <A extends Annotation> A[] getAnnotationsByType(Class<A> annotationType) {
		return (A[]) Array.newInstance( annotationType, 0 );
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof AbstractKspType otherType
			&& getKind() == otherType.getKind()
			&& toString().equals( otherType.toString() );
	}

	@Override
	public int hashCode() {
		return toString().hashCode();
	}
}
