export function CategoryTabs({
  items,
  value,
  onChange,
  label
}: {
  items: ReadonlyArray<{ value: string; label: string }>;
  value: string;
  onChange: (value: string) => void;
  label: string;
}) {
  return (
    <nav className="category-tabs" aria-label={label}>
      {items.map((item) => (
        <button
          type="button"
          className={value === item.value ? "active" : ""}
          aria-pressed={value === item.value}
          onClick={() => onChange(item.value)}
          key={item.value || "all"}
        >
          {item.label}
        </button>
      ))}
    </nav>
  );
}
