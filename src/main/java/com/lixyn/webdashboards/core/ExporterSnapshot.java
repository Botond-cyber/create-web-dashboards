package com.lixyn.webdashboards.core;

import java.util.List;

public record ExporterSnapshot(String id, String label, String group, Position pos,
                               List<String> lines, long updatedAt) {

}
