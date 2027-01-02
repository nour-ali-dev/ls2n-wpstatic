package fr.ls2n.wpstatic.engine;

/** Runs one site export synchronously. The caller owns job scheduling and persistence. */
@FunctionalInterface
public interface ExportEngine {
    ExportResult export(ExportRequest request);
}
