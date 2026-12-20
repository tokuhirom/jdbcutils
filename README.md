jdbcutils
=========

[![CI](https://github.com/tokuhirom/jdbcutils/actions/workflows/ci.yml/badge.svg)](https://github.com/tokuhirom/jdbcutils/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/me.geso/jdbcutils)](https://central.sonatype.com/artifact/me.geso/jdbcutils)
[![Javadoc](https://javadoc.io/badge2/me.geso/jdbcutils/javadoc.svg)](https://javadoc.io/doc/me.geso/jdbcutils)

This is a tiny utility library for JDBC.

## Features

 * Query object, that contains SQL and parameters
 * Query object builder, supports fluent interface.
 * Query executer, supports fine resource management.

## Javadoc

You can see the javadoc on javadoc.io.

https://javadoc.io/doc/me.geso/jdbcutils

## Development

The tests need a MySQL server with a `test` database.

    docker run -d --rm -p 3306:3306 -e MYSQL_ALLOW_EMPTY_PASSWORD=yes -e MYSQL_DATABASE=test mysql:8.4
    ./gradlew build

Use `-Dtest.dburl=... -Dtest.dbuser=... -Dtest.dbpassword=...` to point the tests at another server.

## Release

Publish a GitHub release whose tag is the version (e.g. `2.2.1`).
`.github/workflows/release.yml` then publishes it to Maven Central.
