
import { useState } from "react";
import "./App.css";

import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer
} from "recharts";

function App() {
  const [stock, setStock] = useState(1000);
  const [strike, setStrike] = useState(1050);
  const [time, setTime] = useState(0.08219178);
  const [rate, setRate] = useState(0.06);
  const [volatility, setVolatility] = useState(0.20);

  const [result, setResult] = useState(null);
  const [chartData, setChartData] = useState([]);

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [chartLoading, setChartLoading] = useState(false);

  // Calculate option price and Greeks
  async function calculatePrice() {
    try {
      setLoading(true);
      setError("");

      const params = new URLSearchParams({
        stock,
        strike,
        time,
        rate,
        volatility
      });

      const response = await fetch(
        `http://localhost:8080/api/pricing/call?${params}`
      );

      if (!response.ok) {
        throw new Error("Pricing calculation failed.");
      }

      const data = await response.json();
      setResult(data);

    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  // Generate chart using Java backend
  async function generateChart() {
    try {
      setChartLoading(true);
      setError("");

      const baseStock = Number(stock);

      if (!Number.isFinite(baseStock) || baseStock <= 0) {
        throw new Error("Enter a valid stock price.");
      }

      const prices = Array.from({ length: 9 }, (_, i) =>
        Number((baseStock * (0.8 + i * 0.05)).toFixed(2))
      );

      const data = await Promise.all(
        prices.map(async (price) => {
          const params = new URLSearchParams({
            stock: price,
            strike,
            time,
            rate,
            volatility
          });

          const response = await fetch(
            `http://localhost:8080/api/pricing/call?${params}`
          );

          if (!response.ok) {
            throw new Error("Chart calculation failed.");
          }

          const result = await response.json();

          return {
            stockPrice: price,
            callPrice: result.callPrice
          };
        })
      );

      setChartData(data);

    } catch (err) {
      setError(err.message);
    } finally {
      setChartLoading(false);
    }
  }

  return (
    <div className="app">

      {/* Navigation */}
      <header className="navbar">
        <h2>PANAMA<span>MATRIX</span></h2>
        <p>QUANTITATIVE PRICING ENGINE</p>
      </header>

      <main className="main-content">

        {/* Page Heading */}
        <div className="page-heading">
          <div>
            <h1>Pricing Dashboard</h1>
            <p>Black-Scholes Option Analytics</p>
          </div>

          <span className="status">ENGINE ONLINE</span>
        </div>

        {/* Dashboard */}
        <section className="dashboard-grid">

          {/* Input Parameters */}
          <div className="panel input-panel">

            <h3>Option Parameters</h3>

            <label>Stock Price</label>
            <input
              type="number"
              value={stock}
              onChange={e => setStock(e.target.value)}
            />

            <label>Strike Price</label>
            <input
              type="number"
              value={strike}
              onChange={e => setStrike(e.target.value)}
            />

            <label>Time to Expiry (Years)</label>
            <input
              type="number"
              value={time}
              onChange={e => setTime(e.target.value)}
            />

            <label>Risk-Free Rate</label>
            <input
              type="number"
              value={rate}
              onChange={e => setRate(e.target.value)}
            />

            <label>Volatility</label>
            <input
              type="number"
              value={volatility}
              onChange={e => setVolatility(e.target.value)}
            />

            <button
              onClick={calculatePrice}
              disabled={loading}
            >
              {loading ? "Calculating..." : "Calculate Price"}
            </button>

            {error && <p className="error">{error}</p>}

          </div>

          {/* Pricing Results */}
          <div className="results-area">

            <div className="panel price-panel">
              <p>CALL OPTION PRICE</p>

              <h1>
                {result ? result.callPrice.toFixed(2) : "--"}
              </h1>

              <span>Black-Scholes Valuation</span>
            </div>

            <h3 className="greeks-heading">Option Greeks</h3>

            <div className="greeks-grid">

              <div className="panel metric-card">
                <p>DELTA</p>
                <h2>
                  {result ? result.delta.toFixed(6) : "--"}
                </h2>
              </div>

              <div className="panel metric-card">
                <p>GAMMA</p>
                <h2>
                  {result ? result.gamma.toFixed(6) : "--"}
                </h2>
              </div>

              <div className="panel metric-card">
                <p>THETA</p>
                <h2>
                  {result ? result.theta.toFixed(6) : "--"}
                </h2>
              </div>

              <div className="panel metric-card">
                <p>VEGA</p>
                <h2>
                  {result ? result.vega.toFixed(6) : "--"}
                </h2>
              </div>

            </div>
          </div>

        </section>

        {/* Pricing Chart */}
        <section className="panel chart-panel">

          <h3>Stock Price vs Call Option Price</h3>

          <p className="chart-description">
            Analyze how option value changes with stock price.
          </p>

          <button
            onClick={generateChart}
            disabled={chartLoading}
          >
            {chartLoading
              ? "Generating Chart..."
              : "Generate Pricing Chart"}
          </button>

          {chartData.length > 0 && (
            <div className="chart-container">

              <ResponsiveContainer width="100%" height={350}>
                <LineChart data={chartData}>

                  <CartesianGrid
                    strokeDasharray="3 3"
                    stroke="#334155"
                  />

                  <XAxis
                    dataKey="stockPrice"
                    stroke="#94a3b8"
                    label={{
                      value: "Stock Price",
                      position: "insideBottom",
                      offset: -5,
                      fill: "#94a3b8"
                    }}
                  />

                  <YAxis
                    stroke="#94a3b8"
                    label={{
                      value: "Call Price",
                      angle: -90,
                      position: "insideLeft",
                      fill: "#94a3b8"
                    }}
                  />

                  <Tooltip
                    contentStyle={{
                      background: "#142136",
                      border: "1px solid #38bdf8",
                      color: "#ffffff"
                    }}
                    formatter={(value) => [
                      Number(value).toFixed(4),
                      "Call Price"
                    ]}
                  />

                  <Line
                    type="monotone"
                    dataKey="callPrice"
                    stroke="#38bdf8"
                    strokeWidth={3}
                    dot={{
                      r: 4,
                      fill: "#38bdf8"
                    }}
                    activeDot={{ r: 7 }}
                  />

                </LineChart>
              </ResponsiveContainer>

            </div>
          )}

        </section>

      </main>
    </div>
  );
}

export default App;
