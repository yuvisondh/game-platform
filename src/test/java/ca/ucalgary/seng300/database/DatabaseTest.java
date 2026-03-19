package ca.ucalgary.seng300.database;

import org.junit.jupiter.api.*;

import java.io.Serializable;
import java.io.File;

import ca.ucalgary.seng300.Config;

public class DatabaseTest {
    static class TestData implements Serializable {
        private String value;

        public TestData(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public String setValue(String value) {
            this.value = value;
            return this.value;
        }
    }
    static class TestDatabase extends Database<TestData> {
        private TestDatabase() {
            super(TestData.class, "test_database");
        }

        public void saveData(String value) {
            this.getData().setValue(value);
            this.saveDatabase();
        }

        public TestData getTestData() {
            return this.getData();
        }

        @Override
        protected TestData getDefaultData() {
            return new TestData("default");
        }
    }

    private static TestDatabase testDatabase;

    @BeforeAll
    public static void setUp() {
        testDatabase = Database.getInstance(TestDatabase.class);
        testDatabase.connect();
    }
    @BeforeEach
    public void resetDatabase() {
        testDatabase.saveData("default");
    }

    @AfterAll
    public static void tearDown() {
        File folder = new File(Config.DATABASE_FOLDER);
        if (folder.exists() && folder.isDirectory()) {
            for (File file : folder.listFiles()) {
                file.delete();
            }
        }
        folder.delete();
    }


    @Test
    public void testDefaultData() {
        TestData data = testDatabase.getTestData();
        Assertions.assertEquals("default", data.getValue());
    }

    @Test
    public void testSaveAndLoad() {
        testDatabase.saveData("test_value");
        TestData loadedData = testDatabase.getTestData();
        Assertions.assertEquals("test_value", loadedData.getValue());
    }

    @Test
    public void testExistingData() {
        testDatabase.saveData("existing_value");

        TestDatabase newInstance = Database.getInstance(TestDatabase.class);
        newInstance.connect();
        TestData loadedData = newInstance.getTestData();
        Assertions.assertEquals("existing_value", loadedData.getValue());
    }
}

