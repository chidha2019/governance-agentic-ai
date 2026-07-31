package com.enterprise.governance.gateway;

import com.enterprise.governance.model.Models.Candidate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.integrations.mock", havingValue = "false")
public class DatabricksRestGateway implements DatabricksGateway {
    private final RestClient client;
    private final String warehouseId;

    public DatabricksRestGateway(RestClient.Builder builder,
                                 @Value("${databricks.host}") String host,
                                 @Value("${databricks.token}") String token,
                                 @Value("${databricks.sql-warehouse-id:}") String warehouseId) {
        this.client = builder.baseUrl(host).defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token).build();
        this.warehouseId = warehouseId;
    }

    @Override
    public List<Candidate> search(String entity, String attribute) {
        if (warehouseId == null || warehouseId.isBlank()) return searchTables(entity, attribute);
        String escapedEntity = entity.replace("'", "''");
        String escapedAttribute = attribute == null ? "" : attribute.replace("'", "''");
        String sql = "SELECT table_catalog,table_schema,table_name,column_name,data_type,is_nullable,comment " +
                "FROM system.information_schema.columns WHERE lower(table_name)=lower('" + escapedEntity + "') " +
                "OR lower(column_name)=lower('" + escapedAttribute + "') LIMIT 200";
        StatementRequest req = new StatementRequest(warehouseId, sql, "JSON_ARRAY", "INLINE", "WAIT", "30s");
        StatementResponse response = client.post().uri("/api/2.0/sql/statements").body(req).retrieve().body(StatementResponse.class);
        if (response == null || response.result() == null || response.result().data_array() == null) return List.of();
        List<Candidate> out = new ArrayList<>();
        for (List<Object> row : response.result().data_array()) {
            out.add(new Candidate("DATABRICKS", String.join(".", str(row, 0), str(row, 1), str(row, 2), str(row, 3)),
                    str(row, 3), "COLUMN", String.join(".", str(row, 0), str(row, 1), str(row, 2)), str(row, 6),
                    str(row, 4), "YES".equalsIgnoreCase(str(row, 5)), "ACTIVE", 0, Map.of()));
        }
        return out;
    }

    private List<Candidate> searchTables(String entity, String attribute) {
        CatalogPage catalogs = client.get().uri("/api/2.1/unity-catalog/catalogs?max_results=0").retrieve().body(CatalogPage.class);
        if (catalogs == null || catalogs.catalogs() == null) return List.of();
        List<Candidate> out = new ArrayList<>();
        for (Catalog c : catalogs.catalogs()) {
            SchemaPage schemas = client.get().uri(u -> u.path("/api/2.1/unity-catalog/schemas").queryParam("catalog_name", c.name()).queryParam("max_results", 0).build()).retrieve().body(SchemaPage.class);
            if (schemas == null || schemas.schemas() == null) continue;
            for (Schema s : schemas.schemas()) {
                TablePage tables = client.get().uri(u -> u.path("/api/2.1/unity-catalog/tables").queryParam("catalog_name", c.name()).queryParam("schema_name", s.name()).queryParam("max_results", 0).build()).retrieve().body(TablePage.class);
                if (tables == null || tables.tables() == null) continue;
                for (Table t : tables.tables())
                    if (normalize(t.name()).contains(normalize(entity)))
                        out.add(new Candidate("DATABRICKS", t.full_name(), t.name(), t.table_type(), c.name() + "." + s.name(), t.comment(), null, null, "ACTIVE", 0, Map.of()));
            }
        }
        return out;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private static String str(List<Object> row, int i) {
        return row.size() > i && row.get(i) != null ? row.get(i).toString() : "";
    }

    @Override
    public String submitSql(String sql) {
        if (warehouseId.isBlank()) throw new IllegalStateException("databricks.sql-warehouse-id is required");
        StatementResponse response = client.post().uri("/api/2.0/sql/statements").body(new StatementRequest(warehouseId, sql, "JSON_ARRAY", "INLINE", "WAIT", "30s")).retrieve().body(StatementResponse.class);
        return response == null ? null : response.statement_id();
    }

    @Override
    public String createPipeline(String name, String notebookPath) {
        throw new UnsupportedOperationException("Wire Lakeflow Pipelines API after confirming target workspace contract");
    }

    @Override
    public void publishLineage(String source, String target, String processName) { /* lineage is normally captured by executed UC workloads */ }

    record CatalogPage(List<Catalog> catalogs, String next_page_token) {
    }

    record Catalog(String name) {
    }

    record SchemaPage(List<Schema> schemas, String next_page_token) {
    }

    record Schema(String name) {
    }

    record TablePage(List<Table> tables, String next_page_token) {
    }

    record Table(String name, String full_name, String table_type, String comment) {
    }

    record StatementRequest(String warehouse_id, String statement, String format, String disposition, String wait_timeout_mode, String wait_timeout) {
    }

    record StatementResponse(String statement_id, Result result) {
    }

    record Result(List<List<Object>> data_array) {
    }
}
