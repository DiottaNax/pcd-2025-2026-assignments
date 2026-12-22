package com.unibo.diottanax.el;

import io.vertx.core.file.FileProps;

record FilePropsWithName(String name, FileProps props) {}
