using System;
using MySqlConnector;

class Program
{
    static void Main()
    {
        string connString = "Server=localhost;Database=growsmart_db;User=root;Password=maggie05;";
        try
        {
            using (var conn = new MySqlConnection(connString))
            {
                conn.Open();
                Console.WriteLine("Connected to database.");
                
                // 1. Check if column exists
                string checkSql = "SHOW COLUMNS FROM Profiles LIKE 'ProfileImage'";
                bool exists = false;
                using (var cmd = new MySqlCommand(checkSql, conn))
                {
                    using (var reader = cmd.ExecuteReader())
                    {
                        if (reader.Read()) exists = true;
                    }
                }

                if (!exists)
                {
                    Console.WriteLine("Adding 'ProfileImage' column to 'Profiles' table...");
                    string alterSql = "ALTER TABLE Profiles ADD ProfileImage LONGTEXT NOT NULL DEFAULT ''";
                    using (var cmd = new MySqlCommand(alterSql, conn))
                    {
                        cmd.ExecuteNonQuery();
                        Console.WriteLine("Column 'ProfileImage' added successfully!");
                    }
                }
                else
                {
                    Console.WriteLine("Column 'ProfileImage' already exists.");
                }

                // 2. Also check and add other potentially missing columns found in migrations
                AddColumnIfMissing(conn, "Profiles", "Phone", "LONGTEXT NOT NULL DEFAULT ''");
                AddColumnIfMissing(conn, "Profiles", "Address", "LONGTEXT NOT NULL DEFAULT ''");
                AddColumnIfMissing(conn, "Profiles", "FirstName", "LONGTEXT NOT NULL DEFAULT ''");
                AddColumnIfMissing(conn, "Profiles", "LastName", "LONGTEXT NOT NULL DEFAULT ''");
                
                Console.WriteLine("Database schema sync complete.");
            }
        }
        catch (Exception ex)
        {
            Console.WriteLine("CRITICAL ERROR: " + ex.Message);
            Console.WriteLine(ex.StackTrace);
        }
    }

    static void AddColumnIfMissing(MySqlConnection conn, string table, string column, string type)
    {
        string checkSql = $"SHOW COLUMNS FROM {table} LIKE '{column}'";
        bool exists = false;
        using (var cmd = new MySqlCommand(checkSql, conn))
        {
            using (var reader = cmd.ExecuteReader())
            {
                if (reader.Read()) exists = true;
            }
        }

        if (!exists)
        {
            Console.WriteLine($"Adding missing '{column}' column to '{table}' table...");
            string alterSql = $"ALTER TABLE {table} ADD {column} {type}";
            using (var cmd = new MySqlCommand(alterSql, conn))
            {
                cmd.ExecuteNonQuery();
                Console.WriteLine($"Column '{column}' added successfully!");
            }
        }
    }
}
