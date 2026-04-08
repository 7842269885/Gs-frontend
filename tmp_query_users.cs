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
                string sql = "SELECT Id, Email, PasswordHash FROM users;";
                using (var cmd = new MySqlCommand(sql, conn))
                {
                    using (var reader = cmd.ExecuteReader())
                    {
                        Console.WriteLine("Id | Email | PasswordHash");
                        while (reader.Read())
                        {
                            Console.WriteLine($"{reader["Id"]} | {reader["Email"]} | {reader["PasswordHash"]}");
                        }
                    }
                }
            }
        }
        catch (Exception ex)
        {
            Console.WriteLine("Error: " + ex.Message);
        }
    }
}
