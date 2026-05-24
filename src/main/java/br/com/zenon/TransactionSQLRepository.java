package br.com.zenon;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements ITransactionListRepository {

    private Connection connection = getConnection();

    @Override
    public Optional<Transaction> getTransactionFirstPorNomeOrigem(String nome) {
        String sql = String.format("SELECT step, type, amount, origin_name, origin_old_balance, origin_new_balance, recipient_name, recipient_old_balance, recipient_new_balance, is_fraud, is_flagged_fraud FROM meudb.zenon_bank.transactions  " +
                        " WHERE (origin_name = '%s' )", nome );
        try(Connection connection = getConnection();
            Statement statement = connection.createStatement();
            ResultSet r = statement.executeQuery(sql);) {

                if (r.next()) {

                    int coluna = 0;
                    Integer step = r.getInt(++coluna);
                    String stype = r.getString(++coluna).trim();
                    IO.println("stype: " + stype);
                    Type type = Type.valueOf(stype);
                    BigDecimal amount = r.getBigDecimal(++coluna);
                    String originName = r.getString(++coluna);
                    BigDecimal originOldBalance = r.getBigDecimal(++coluna);
                    BigDecimal origiNewBalance = r.getBigDecimal(++coluna);
                    String recipientName = r.getString(++coluna);
                    BigDecimal recipientOldBalance = r.getBigDecimal(++coluna);
                    BigDecimal recipientNewBalance = r.getBigDecimal(++coluna);
                    Boolean isFraud = r.getBoolean(++coluna);
                    Boolean is_flagged_fraud = r.getBoolean(++coluna);
                    Transaction transaction = new Transaction(
                            step,
                            type,
                            amount,
                            new TransactionCustomer(originName, originOldBalance, origiNewBalance),
                            new TransactionCustomer(recipientName, recipientOldBalance, recipientNewBalance),
                            isFraud,
                            is_flagged_fraud
                    );

                    return Optional.of(transaction);
                }


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    @Override
    public Optional<Transaction> getTransactionLastPorNomeOrigem(String nome) {
        return Optional.empty();
    }

    @Override
    public boolean save(Transaction transaction) {
        return prepareStatement(transaction);
    }

    private boolean statement(Transaction transaction) {
        try(Statement statement = connection.createStatement();) {

            String sql = String.format("INSERT INTO meudb.zenon_bank.transactions (step, type, amount, origin_name, origin_old_balance, origin_new_balance, recipient_name, recipient_old_balance, recipient_new_balance, is_fraud, is_flagged_fraud) " +
                            "VALUES (%s,'%s', %s, '%s', %s, %s, '%s', %s, %s, %b, %b )",
                    transaction.step(),
                    transaction.type().name(),
                    transaction.amount(),
                    transaction.origin().name(),
                    transaction.origin().oldbalance(),
                    transaction.origin().newbalance(),
                    transaction.recipient().name(),
                    transaction.recipient().oldbalance(),
                    transaction.recipient().newbalance(),
                    transaction.isFraud(),
                    transaction.isFlaggedFraud()
            );

            return statement.execute(sql);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    private boolean prepareStatement(Transaction transaction) {
        String sql = "INSERT INTO meudb.zenon_bank.transactions (step, type, amount, origin_name, origin_old_balance, origin_new_balance, recipient_name, recipient_old_balance, recipient_new_balance, is_fraud, is_flagged_fraud) " +
        "VALUES (? , ? ,  ? , ? , ? , ? , ? , ? , ? , ? , ? )";
        try(PreparedStatement statement = connection.prepareStatement(sql);) {

            statement.setInt(1, transaction.step());
            statement.setString(2, transaction.type().name());
            statement.setBigDecimal(3, transaction.amount());
            statement.setString(4, transaction.origin().name());
            statement.setBigDecimal(5, transaction.origin().oldbalance());
            statement.setBigDecimal(6, transaction.origin().newbalance());
            statement.setString(7, transaction.recipient().name());
            statement.setBigDecimal(8, transaction.recipient().oldbalance());
            statement.setBigDecimal(9, transaction.recipient().newbalance());
            statement.setBoolean(10, transaction.isFraud());
            statement.setBoolean(11, transaction.isFlaggedFraud());

            return statement.execute();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean saveAll(List<Transaction> lista) {
        return prepareStatementBatch(lista);
    }

    private boolean statementBatch(List<Transaction> lista) {
        int batchCont = 0;

        try(Statement statement = connection.createStatement();) {
            for (Transaction transaction : lista) {
                String sql = String.format("INSERT INTO meudb.zenon_bank.transactions (step, type, amount, origin_name, origin_old_balance, origin_new_balance, recipient_name, recipient_old_balance, recipient_new_balance, is_fraud, is_flagged_fraud) " +
                                "VALUES (%s,'%s', %s, '%s', %s, %s, '%s', %s, %s, %b, %b )",
                        transaction.step(),
                        transaction.type().name(),
                        transaction.amount(),
                        transaction.origin().name(),
                        transaction.origin().oldbalance(),
                        transaction.origin().newbalance(),
                        transaction.recipient().name(),
                        transaction.recipient().oldbalance(),
                        transaction.recipient().newbalance(),
                        transaction.isFraud(),
                        transaction.isFlaggedFraud()
                );
                statement.addBatch(sql);
                batchCont += 1;

                if(batchCont > 100){
                    statement.executeBatch();
                    statement.clearBatch();
                    batchCont = 0;
                }

            }
            statement.executeBatch();
            statement.clearBatch();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    private boolean prepareStatementBatch(List<Transaction> lista) {
        int batchCont = 0;
        String sql = "INSERT INTO meudb.zenon_bank.transactions (step, type, amount, origin_name, origin_old_balance, origin_new_balance, recipient_name, recipient_old_balance, recipient_new_balance, is_fraud, is_flagged_fraud) " +
                "VALUES (? , ? ,  ? , ? , ? , ? , ? , ? , ? , ? , ? )";

        try(PreparedStatement statement = connection.prepareStatement(sql); ) {
            for (Transaction transaction : lista) {

                statement.setInt(1, transaction.step());
                statement.setString(2, transaction.type().name());
                statement.setBigDecimal(3, transaction.amount());
                statement.setString(4, transaction.origin().name());
                statement.setBigDecimal(5, transaction.origin().oldbalance());
                statement.setBigDecimal(6, transaction.origin().newbalance());
                statement.setString(7, transaction.recipient().name());
                statement.setBigDecimal(8, transaction.recipient().oldbalance());
                statement.setBigDecimal(9, transaction.recipient().newbalance());
                statement.setBoolean(10, transaction.isFraud());
                statement.setBoolean(11, transaction.isFlaggedFraud());

                statement.addBatch();
                batchCont += 1;

                if(batchCont > 1000){
                    statement.executeBatch();
                    statement.clearBatch();
                    batchCont = 0;
                }

            }
            statement.executeBatch();
            statement.clearBatch();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return true;
    }

    private Connection getConnection() {
        try {
            if(connection == null || connection.isClosed()) {

                connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/meudb?stringtype=unspecified", "rogerio", "rogerio");
            }
            return connection;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
