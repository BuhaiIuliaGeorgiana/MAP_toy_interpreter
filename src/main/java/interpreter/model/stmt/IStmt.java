package interpreter.model.stmt;

import interpreter.PrgState;
import interpreter.exceptions.MyException;
import java.util.Optional;
public interface IStmt {
    Optional<PrgState> execute(PrgState state) throws MyException;
}
