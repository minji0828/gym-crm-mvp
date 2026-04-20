import SurfaceCard from "../../../shared/ui/SurfaceCard";

export default function DashboardMetrics({ metrics }) {
  return (
    <section className="metric-grid">
      {metrics.map((metric) => (
        <SurfaceCard className="metric-card" key={metric.label}>
          <span>{metric.label}</span>
          <strong>{metric.value}</strong>
          <p>{metric.caption}</p>
        </SurfaceCard>
      ))}
    </section>
  );
}
