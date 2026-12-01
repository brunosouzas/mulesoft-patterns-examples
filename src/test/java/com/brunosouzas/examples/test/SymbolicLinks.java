package com.brunosouzas.examples.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Test helper: Mule has no operation that creates a symbolic link. */
public final class SymbolicLinks {

	private SymbolicLinks() {
	}

	public static String create(String link, String target) throws IOException {
		return Files.createSymbolicLink(Path.of(link), Path.of(target)).toString();
	}
}
