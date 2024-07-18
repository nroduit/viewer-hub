package org.weasis.manager.back.util;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class Retryable<T> {

	private Supplier<T> action = () -> null;

	private Predicate<T> successCondition = ($) -> true;

	private int numberOfTries = 3;

	private long delay = 1000L;

	private Supplier<T> fallback = () -> null;

	public static <A> Retryable<A> of(Supplier<A> action) {
		return new Retryable<A>().run(action);
	}

	public Retryable<T> run(Supplier<T> action) {
		this.action = action;
		return this;
	}

	public Retryable<T> successIs(Predicate<T> successCondition) {
		this.successCondition = successCondition;
		return this;
	}

	public Retryable<T> retries(int numberOfTries) {
		this.numberOfTries = numberOfTries;
		return this;
	}

	public Retryable<T> delay(long delay) {
		this.delay = delay;
		return this;
	}

	public Retryable<T> orElse(Supplier<T> fallback) {
		this.fallback = fallback;
		return this;
	}

	public T execute() {
		for (int i = 0; i < this.numberOfTries; i++) {
			T t = this.action.get();
			if (this.successCondition.test(t)) {
				return t;
			}

			try {
				Thread.sleep(this.delay);
			}
			catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
		return this.fallback.get();
	}

}