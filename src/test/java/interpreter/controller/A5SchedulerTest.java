package interpreter.controller;

import interpreter.PrgState;
import interpreter.model.exp.ReadHeapExp;
import interpreter.model.exp.ValueExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.NewStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.type.RefType;
import interpreter.model.value.IntValue;
import interpreter.model.value.RefValue;
import interpreter.repository.Repository;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class A5SchedulerTest {

    @TempDir
    Path dir;

    @Test
    void removeCompletedPrgKeepsOnlyActiveStates() throws Exception {
        PrgState active = PrgState.of(new NopStmt());
        PrgState completed = PrgState.of(new NopStmt());
        completed.oneStep();

        Controller controller = new Controller(
                new Repository(active, dir.resolve("filter.log").toString()), false);

        var remaining = controller.removeCompletedPrg(List.of(completed, active));

        assertEquals(List.of(active), remaining);
        assertDoesNotThrow(() -> remaining.add(PrgState.of(new NopStmt())));
    }

    @Test
    @Timeout(20)
    void example11ProducesExpectedOutputAndSharedHeap() throws Exception {
        PrgState parent = PrgState.of(Examples.ex11());
        Path log = dir.resolve("example11.log");
        Repository repo = new Repository(parent, log.toString());

        new Controller(repo, false).allStep();

        assertEquals(List.of(new IntValue(10), new IntValue(30),
                new IntValue(32), new IntValue(30)), parent.getOut().toList());
        assertEquals(new IntValue(10), parent.getSymTable().lookup("v"));
        assertEquals(new RefValue(1, new IntType()), parent.getSymTable().lookup("a"));
        assertEquals(Map.of(1, new IntValue(30)), parent.getHeap().getContent());
        assertFalse(parent.isNotCompleted());

        // Both independently identified states were logged.
        long distinctIds = Files.readAllLines(log).stream()
                .filter(line -> line.startsWith("Id: "))
                .distinct()
                .count();
        assertEquals(2L, distinctIds);
    }

    @Test
    @Timeout(20)
    void garbageCollectorKeepsAddressReferencedOnlyByChild() throws Exception {
        // Parent initially owns address 1; after fork it allocates address 2.
        // Child waits long enough that it reads address 1 only after the parent
        // has overwritten its own reference and a subsequent GC round has run.
        IStmt childBody = new CompStmt(new NopStmt(),
                new CompStmt(new NopStmt(),
                        new PrintStmt(new ReadHeapExp(new VarExp("a")))));

        IStmt program = new CompStmt(
                new VarDeclStmt("a", new RefType(new IntType())),
                new CompStmt(
                        new NewStmt("a", new ValueExp(new IntValue(20))),
                        new CompStmt(new ForkStmt(childBody),
                                new NewStmt("a", new ValueExp(new IntValue(30))))));

        PrgState parent = PrgState.of(program);
        Repository repo = new Repository(parent, dir.resolve("childGC.log").toString());

        new Controller(repo, false).allStep();

        assertEquals(new RefValue(2, new IntType()), parent.getSymTable().lookup("a"));
        assertEquals(List.of(new IntValue(20)), parent.getOut().toList());
        assertEquals(new IntValue(20), parent.getHeap().get(1));
    }
}
