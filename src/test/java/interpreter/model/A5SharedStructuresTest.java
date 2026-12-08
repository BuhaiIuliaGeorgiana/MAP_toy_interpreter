package interpreter.model;

import interpreter.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.MyHeap;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class A5SharedStructuresTest {

    @Test
    @Timeout(20)
    void concurrentHeapAllocationsHaveUniqueAddressesAndCorrectValues()
            throws Exception {
        IHeap heap = new MyHeap();
        int count = 1000;
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int value = i;
            tasks.add(() -> heap.allocate(new IntValue(value)));
        }

        var executor = Executors.newFixedThreadPool(8);
        try {
            var results = executor.invokeAll(tasks);
            Set<Integer> addresses = new HashSet<>();
            for (int i = 0; i < count; i++) {
                int address = results.get(i).get();
                assertTrue(address > 0);
                assertTrue(addresses.add(address), "Duplicate heap address");
                assertEquals(new IntValue(i), heap.get(address));
            }
            assertEquals(count, heap.getContent().size());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @Timeout(20)
    void concurrentProgramStateCreationProducesDistinctIds() throws Exception {
        int count = 500;
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            tasks.add(() -> PrgState.of(new NopStmt()).getId());
        }

        var executor = Executors.newFixedThreadPool(8);
        try {
            Set<Integer> ids = new HashSet<>();
            for (var result : executor.invokeAll(tasks)) {
                assertTrue(ids.add(result.get()), "Duplicate program state ID");
            }
            assertEquals(count, ids.size());
        } finally {
            executor.shutdownNow();
        }
    }
}
