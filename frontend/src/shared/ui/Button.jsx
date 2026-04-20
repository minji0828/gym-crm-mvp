export function PrimaryButton({ className = "", ...props }) {
  return <button className={`button button-primary ${className}`.trim()} {...props} />;
}

export function SecondaryButton({ className = "", ...props }) {
  return <button className={`button button-secondary ${className}`.trim()} {...props} />;
}
