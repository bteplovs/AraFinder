-- Test Line Comment

CREATE TABLE test
(
    id   INTEGER PRIMARY KEY,
    name TEXT -- Test Inline comment
);

/* Test
   Multiline
   comment
*/
INSERT INTO test (name)
VALUES ('Alice');