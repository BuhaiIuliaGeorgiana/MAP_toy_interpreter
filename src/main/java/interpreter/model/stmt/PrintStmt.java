package interpreter.model.stmt;

import interpreter.PrgState;
import interpreter.exceptions.MyException;
import interpreter.model.exp.IExp;
import java.util.Optional;
public record PrintStmt(IExp ex) implements IStmt{
    public Optional<PrgState> execute(PrgState state) throws MyException{
        state.getOut().add(ex.eval(state.getSymTable(), state.getHeap()));
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "print(" + ex + ")";
    }

}
