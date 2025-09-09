-- Test Line Comment

CREATE TABLE test
(
    id   INTEGER PRIMARY KEY,
    -- mid statement comment
    name TEXT -- Test Inline comment
);

/* Test
   Multiline
   comment
*/
INSERT INTO test (name)
/*
mid statement multiline comment
*/
VALUES ('Alice');


INSERT INTO test (name)
/*
mid statement multiline comment
-- a multiline comment inside  */
VALUES ('Brian');