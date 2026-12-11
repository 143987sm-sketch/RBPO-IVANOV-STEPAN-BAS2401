

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'news_service') THEN
        CREATE USER news_service WITH PASSWORD 'news_dev';
    ELSE
        ALTER USER news_service WITH PASSWORD 'news_dev';
    END IF;
END
$$;

GRANT CONNECT ON DATABASE postgres TO news_service;
GRANT USAGE ON SCHEMA public TO news_service;

GRANT SELECT, INSERT, UPDATE, DELETE ON TABLE
    users,
    editorial_sections,
    articles,
    editorial_reviews,
    edition_issues,
    edition_issue_articles
TO news_service;

GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO news_service;