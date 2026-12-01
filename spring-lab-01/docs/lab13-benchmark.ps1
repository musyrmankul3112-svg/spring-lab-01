param(
    [Parameter(Mandatory = $true)]
    [string]$Url,

    [int]$Requests = 2000,
    [int]$Concurrency = 200
)

$ErrorActionPreference = 'Stop'

$source = @'
using System;
using System.Linq;
using System.Net.Http;
using System.Threading;
using System.Threading.Tasks;

public sealed class Lab13LoadResult
{
    public string Url { get; set; }
    public int Requests { get; set; }
    public int Concurrency { get; set; }
    public double RequestsPerSecond { get; set; }
    public double P50Milliseconds { get; set; }
    public double P99Milliseconds { get; set; }
    public int Errors { get; set; }
}

public static class Lab13LoadRunner
{
    private static readonly HttpClient Client = new HttpClient(
        new SocketsHttpHandler { MaxConnectionsPerServer = 512 })
    {
        Timeout = TimeSpan.FromSeconds(90)
    };

    public static Lab13LoadResult Run(string url, int requests, int concurrency)
    {
        var latency = new double[requests];
        var gate = new SemaphoreSlim(concurrency, concurrency);
        var errors = 0;
        var clock = System.Diagnostics.Stopwatch.StartNew();
        var tasks = Enumerable.Range(0, requests).Select(async index =>
        {
            await gate.WaitAsync().ConfigureAwait(false);
            var timer = System.Diagnostics.Stopwatch.StartNew();
            try
            {
                using var response = await Client.GetAsync(url).ConfigureAwait(false);
                await response.Content.ReadAsByteArrayAsync().ConfigureAwait(false);
                if (!response.IsSuccessStatusCode)
                    Interlocked.Increment(ref errors);
            }
            catch
            {
                Interlocked.Increment(ref errors);
            }
            finally
            {
                timer.Stop();
                latency[index] = timer.Elapsed.TotalMilliseconds;
                gate.Release();
            }
        }).ToArray();

        Task.WhenAll(tasks).GetAwaiter().GetResult();
        clock.Stop();
        Array.Sort(latency);
        return new Lab13LoadResult
        {
            Url = url,
            Requests = requests,
            Concurrency = concurrency,
            RequestsPerSecond = Math.Round(requests / clock.Elapsed.TotalSeconds, 2),
            P50Milliseconds = Math.Round(Percentile(latency, 0.50), 2),
            P99Milliseconds = Math.Round(Percentile(latency, 0.99), 2),
            Errors = errors
        };
    }

    private static double Percentile(double[] sorted, double percentile)
    {
        var index = Math.Max(0, (int)Math.Ceiling(percentile * sorted.Length) - 1);
        return sorted[index];
    }
}
'@

if (-not ('Lab13LoadRunner' -as [type])) {
    Add-Type -TypeDefinition $source -Language CSharp
}

[Lab13LoadRunner]::Run($Url, $Requests, $Concurrency) | ConvertTo-Json -Depth 3
