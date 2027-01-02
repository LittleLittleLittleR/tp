package seedu.hirebase.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static seedu.hirebase.testutil.TypicalPersons.getTypicalHireBase;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import seedu.hirebase.commons.exceptions.DataLoadingException;
import seedu.hirebase.logic.commands.exceptions.CommandException;
import seedu.hirebase.model.Model;
import seedu.hirebase.model.ModelManager;
import seedu.hirebase.model.UserPrefs;
import seedu.hirebase.storage.JsonHireBaseStorage;
import seedu.hirebase.storage.JsonUserPrefsStorage;
import seedu.hirebase.storage.StorageManager;

/**
 * Checks, with a real data file, that commands which only show information never write it,
 * while commands that change records still do.
 */
public class ReadOnlyCommandSaveTest {
    private static final String UNREADABLE_DATA = "{ this is not valid JSON";
    private static final String NEWER_DATA = "{ \"candidates\": [] }";
    private static final String ADD_EVENT = "add event n/Interview desc/First round "
            + "from/01/02/2027 10:00 to/01/02/2027 11:00";

    @TempDir
    public Path temporaryFolder;

    private Path dataFile;
    private JsonHireBaseStorage storage;

    @BeforeEach
    public void setUp() {
        dataFile = temporaryFolder.resolve("hirebase.json");
        storage = new JsonHireBaseStorage(dataFile);
    }

    @Test
    public void execute_readOnlyCommandsAfterDataChangedElsewhere_succeedAndKeepNewerData() throws Exception {
        Logic logic = logicWithSavedRecords();
        Files.writeString(dataFile, NEWER_DATA);

        for (String command : List.of("list candidates", "list jobs", "find Alice", "view candidate 1",
                "view event 1", "view calendar", "help", "exit")) {
            logic.execute(command);
            assertEquals(NEWER_DATA, Files.readString(dataFile), command);
        }
    }

    @Test
    public void execute_readOnlyCommandsAfterUnreadableFile_keepOriginalFile() throws Exception {
        Logic logic = logicAfterUnreadableFile();

        for (String command : List.of("list candidates", "list jobs", "find Alice", "view calendar", "help", "exit")) {
            logic.execute(command);
            assertEquals(UNREADABLE_DATA, Files.readString(dataFile), command);
        }
    }

    @Test
    public void execute_changeAfterUnreadableFile_saves() throws Exception {
        Logic logic = logicAfterUnreadableFile();

        logic.execute("clear");

        assertTrue(storage.readHireBase().orElseThrow().getPersonList().isEmpty());
    }

    @Test
    public void execute_changingCommands_saveAndRejectNewerData() throws Exception {
        for (String command : List.of("note 1 Strong", "accept candidate 1", "reject candidate 1",
                "stage candidate 1 ACCEPTED", "edit candidate 1 n/New Name", "delete candidate 1", "clear")) {
            Logic logic = logicWithSavedRecords();
            String before = Files.readString(dataFile);
            logic.execute(command);
            assertNotEquals(before, Files.readString(dataFile), command);

            Logic stale = logicWithSavedRecords();
            Files.writeString(dataFile, NEWER_DATA);
            assertThrows(CommandException.class, () -> stale.execute(command), command);
            assertEquals(NEWER_DATA, Files.readString(dataFile), command);
        }
    }

    /** Returns logic whose candidates and one event are in the data file. */
    private Logic logicWithSavedRecords() throws Exception {
        Files.deleteIfExists(dataFile);
        storage = new JsonHireBaseStorage(dataFile);
        Logic logic = createLogic(new ModelManager(getTypicalHireBase(), new UserPrefs()));
        logic.execute(ADD_EVENT);
        return logic;
    }

    /** Returns logic in the state the app has after it failed to read the data file and started empty. */
    private Logic logicAfterUnreadableFile() throws Exception {
        Files.writeString(dataFile, UNREADABLE_DATA);
        assertThrows(DataLoadingException.class, storage::readHireBase);
        return createLogic(new ModelManager());
    }

    private Logic createLogic(Model model) {
        return new LogicManager(model, new StorageManager(storage,
                new JsonUserPrefsStorage(temporaryFolder.resolve("prefs.json"))));
    }
}
