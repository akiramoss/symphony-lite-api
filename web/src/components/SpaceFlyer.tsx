import { Link } from 'react-router'
import type { Space } from '../api'
import { genreLabel, instrumentLabel, minLevelLabel, spaceTypeLabel } from '../labels'

/** A space as a rehearsal-room flyer: its open positions are the tear-off tabs at the bottom. */
export default function SpaceFlyer({ space }: { space: Space }) {
  const place = [space.city, ...space.genres.map(genreLabel)].filter(Boolean).join(', ')

  return (
    <article className="flyer">
      <Link to={`/spaces/${space.id}`} className="flyer-body">
        <p className="flyer-type">{spaceTypeLabel(space.type)}</p>
        <h3>{space.name}</h3>
        {place && <p className="flyer-place">{place}</p>}
        <p className="flyer-text">{space.description}</p>
        <p className="flyer-members">
          {space.members.length === 1 ? '1 miembro' : `${space.members.length} miembros`}
        </p>
      </Link>
      {space.openPositions.length > 0 ? (
        <ul className="tabs" aria-label="Plazas abiertas">
          {space.openPositions.map((position) => (
            <li key={position.id} className="tab">
              <strong>{instrumentLabel(position.instrument)}</strong>
              <span>{minLevelLabel(position.minLevel)}</span>
            </li>
          ))}
        </ul>
      ) : (
        <p className="tabs-none">Sin plazas abiertas</p>
      )}
    </article>
  )
}
