package org.webtrader.informerexchangerates.exchangerate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import org.webtrader.informerexchangerates.log.Log;

public class ExchangeRateDatabaseLogger
{
    final private static long DATABASE_CONNECT_RETRY_INTERVAL_SECONDS = 5;

    final private static String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    final private static String DATABASE_TABLE_NAME = "exchange_rates";

    final private SimpleDateFormat dateFormatter;

    Connection databaseConnection;

    public ExchangeRateDatabaseLogger()
    {
        this.dateFormatter = new SimpleDateFormat( DATETIME_FORMAT );
        this.connectDatabase();
    }

    private void connectDatabase()
    {
        Log.write( "trying to connect database..." );

        try
        {
            this.databaseConnection = org.webtrader.informerexchangerates.database.mariadb.Connection.createInstance();

            Log.write( "database connection OK" );
        }
        catch( Exception e )
        {
            Log.write( e.getMessage() + ": " + e.getCause().getMessage() );

            this.reconnectToDatabase();
        }
    }

    private void reconnectToDatabase()
    {
        Timer timer    = new Timer();
        TimerTask task = new TimerTask()
        {
            @Override
            public void run()
            {
                connectDatabase();
            }
        };

        timer.schedule( task, DATABASE_CONNECT_RETRY_INTERVAL_SECONDS * 1000 );
    }

    synchronized public void logExchangeRate( ExchangeRate exchangeRate )
    {
        while( true )
        {
            // ПРЕДОХРАНИТЕЛЬ:
            if ( this.databaseConnection == null ) {
                Log.write( "Database not connected yet. Waiting for reconnection..." );
                try {
                    Thread.sleep( DATABASE_CONNECT_RETRY_INTERVAL_SECONDS * 1000 );
                    continue; // Идем на следующую итерацию цикла и проверяем снова
                } catch ( InterruptedException e ) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            try
            {
                if ( this.isExistsRate( exchangeRate ) )
                {
                    this.updateRate( exchangeRate );
                }
                else
                {
                    this.insertRate( exchangeRate );
                }

                break;
            }
            catch ( SQLNonTransientConnectionException e )
            {
                this.connectDatabase();
            }
            catch ( SQLException e )
            {
                throw new RuntimeException( "unable to log exchange rate to database", e );
            }

            try
            {
                Thread.sleep( DATABASE_CONNECT_RETRY_INTERVAL_SECONDS * 1000 );
            }
            catch( InterruptedException e )
            {
                
            }
        }
    }

    private boolean isExistsRate( ExchangeRate exchangeRate ) throws SQLException
    {
        String sql = """
SELECT
    `id`
FROM
    `%s`
WHERE
        `symbol_base` = ?
    AND
        `symbol_quote` = ?
""".formatted( DATABASE_TABLE_NAME );

        PreparedStatement stmt = this.databaseConnection.prepareStatement( sql );

        stmt.setString( 1, exchangeRate.getSymbolBase() );
        stmt.setString( 2, exchangeRate.getSymbolQuote() );

        return stmt.executeQuery().first();
    }

    private void insertRate( ExchangeRate exchangeRate ) throws SQLException
    {
            String sql = """
INSERT INTO `%s`
(
    `symbol_base`,
    `symbol_quote`,
    `rate`,
    `created_at`,
    `updated_at`
)
VALUES
(
    ?,
    ?,
    ?,
    ?,
    ?
)
""".formatted( DATABASE_TABLE_NAME );

        PreparedStatement stmt = this.databaseConnection.prepareStatement( sql );

        stmt.setString( 1, exchangeRate.getSymbolBase() );
        stmt.setString( 2, exchangeRate.getSymbolQuote() );
        stmt.setDouble( 3, exchangeRate.getValue() );
        stmt.setString( 4, this.getCurrentDateTime() );
        stmt.setString( 5, this.getCurrentDateTime() );

        stmt.execute();
    }

    private void updateRate( ExchangeRate exchangeRate ) throws SQLException
    {
        String sql = """
UPDATE
    `%s`
SET
    `rate`       = ?,
    `updated_at` = ?
WHERE
        `symbol_base` = ?
    AND
        `symbol_quote` = ?
""".formatted( DATABASE_TABLE_NAME );

        PreparedStatement stmt = this.databaseConnection.prepareStatement( sql );

        stmt.setDouble( 1, exchangeRate.getValue() );
        stmt.setString( 2, this.getCurrentDateTime() );
        stmt.setString( 3, exchangeRate.getSymbolBase() );
        stmt.setString( 4, exchangeRate.getSymbolQuote() );

        stmt.execute();
    }

    private String getCurrentDateTime()
    {
        return this.dateFormatter.format( new Date() );
    }
}
