package interpreter.model;

import interpreter.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.repository.Repository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class A5RepositoryTest {

    @TempDir
    Path dir;

    @Test
    void getterReturnsIndependentListContainer() {
        PrgState main = PrgState.of(new NopStmt());
        Repository repo = new Repository(main, dir.resolve("repo.log").toString());

        var returned = repo.getPrgList();
        assertEquals(List.of(main), returned);
        assertSame(main, returned.getFirst());
        returned.clear();

        assertEquals(List.of(main), repo.getPrgList());
    }

    @Test
    void setterCopiesListButKeepsTheSameProgramStates() {
        PrgState main = PrgState.of(new NopStmt());
        PrgState child = PrgState.of(new NopStmt());
        Repository repo = new Repository(main, dir.resolve("repo.log").toString());

        var supplied = new ArrayList<>(List.of(main, child));
        repo.setPrgList(supplied);
        supplied.clear();

        var actual = repo.getPrgList();
        assertEquals(List.of(main, child), actual);
        assertSame(main, actual.get(0));
        assertSame(child, actual.get(1));
    }
}
