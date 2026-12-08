package interpreter.model;

import interpreter.PrgState;
import interpreter.exceptions.StatementException;
import interpreter.model.exp.ValueExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.ForkStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class A5PrgStateTest {

    @Test
    void programStatesHaveDistinctIds() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());
        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void completionDependsOnExecutionStack() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());
        assertTrue(state.oneStep().isEmpty());
        assertFalse(state.isNotCompleted());
        assertTrue(state.getExeStack().isEmpty());
    }

    @Test
    void steppingAnEmptyStackThrows() throws Exception {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();
        assertThrows(StatementException.class, state::oneStep);
    }

    @Test
    void forkCreatesIndependentStackAndSymbolTableButSharesOtherStructures()
            throws Exception {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);
        parent.getSymTable().update("v", new IntValue(10));

        var body = new AssignStmt("v", new ValueExp(new IntValue(32)));
        var child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());
        assertNotSame(parent.getExeStack(), child.getExeStack());
        assertNotSame(parent.getSymTable(), child.getSymTable());

        assertSame(parent.getHeap(), child.getHeap());
        assertSame(parent.getOut(), child.getOut());
        assertSame(parent.getFileTable(), child.getFileTable());

        assertEquals(new IntValue(10), child.getSymTable().lookup("v"));
        assertTrue(child.oneStep().isEmpty());
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(10), parent.getSymTable().lookup("v"));
        assertTrue(parent.isNotCompleted());
        assertFalse(child.isNotCompleted());
    }

    @Test
    void oneStepReturnsForkedState() throws Exception {
        PrgState parent = PrgState.of(new ForkStmt(new NopStmt()));

        PrgState child = parent.oneStep().orElseThrow();

        assertFalse(parent.isNotCompleted());
        assertTrue(child.isNotCompleted());
        assertNotEquals(parent.getId(), child.getId());
    }
}
